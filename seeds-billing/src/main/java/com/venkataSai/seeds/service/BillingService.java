package com.venkataSai.seeds.service;

import com.venkataSai.seeds.dto.*;
import com.venkataSai.seeds.enums.CustomerType;
import com.venkataSai.seeds.exception.BusinessException;
import com.venkataSai.seeds.exception.ResourceNotFoundException;
import com.venkataSai.seeds.model.*;
import com.venkataSai.seeds.repository.BillRepository;
import com.venkataSai.seeds.repository.InvoiceSequenceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Core billing service for Venkata Sai Seeds & General Stores.
 *
 * CRITICAL BUSINESS RULES enforced here:
 * 1. Stock is reduced atomically within the same transaction.
 * 2. If any item has insufficient stock, the ENTIRE bill is rolled back.
 * 3. GST (18%) is applied ONLY for DEALER customers.
 * 4. Invoice numbers are unique and generated under a DB-level PESSIMISTIC WRITE lock
 *    to safely handle 600–700 bills/day during peak season.
 * 5. Line item prices are snapshot-frozen at billing time so future price changes
 *    don't retroactively alter historical bills.
 */
@Service
public class BillingService {

    private static final Logger log = LoggerFactory.getLogger(BillingService.class);

    @Value("${app.gst.rate:18.0}")
    private double gstRate;

    @Value("${app.invoice.prefix:VSS}")
    private String invoicePrefix;

    private final BillRepository billRepository;
    private final InvoiceSequenceRepository invoiceSequenceRepository;
    private final ProductService productService;

    public BillingService(BillRepository billRepository,
                          InvoiceSequenceRepository invoiceSequenceRepository,
                          ProductService productService) {
        this.billRepository = billRepository;
        this.invoiceSequenceRepository = invoiceSequenceRepository;
        this.productService = productService;
    }

    // ─── CREATE BILL ──────────────────────────────────────────────────────────

    /**
     * Creates a complete bill in a single atomic transaction.
     *
     * Steps:
     * 1. Validate dealer GST number
     * 2. Validate stock for all items (fail-fast — check all before deducting any)
     * 3. Deduct stock for all items
     * 4. Compute line item totals
     * 5. Compute subTotal, GST, totalAmount
     * 6. Generate unique invoice number
     * 7. Save bill + items together
     *
     * The @Transactional annotation ensures all steps succeed or all are rolled back.
     */
    @Transactional
    public BillResponseDto createBill(BillRequestDto request) {

        // --- Validate Dealer GST ---
        if (request.getCustomerType() == CustomerType.DEALER) {
            if (request.getGstNumber() == null || request.getGstNumber().isBlank()) {
                throw BusinessException.gstNumberRequired();
            }
        }

        // --- Build bill object ---
        Bill bill = Bill.builder()
                .customerName(request.getCustomerName().trim())
                .village(request.getVillage() != null ? request.getVillage().trim() : null)
                .mobileNumber(request.getMobileNumber())
                .customerType(request.getCustomerType())
                .gstNumber(request.getCustomerType() == CustomerType.DEALER
                        ? request.getGstNumber().trim().toUpperCase()
                        : null)
                .paymentType(request.getPaymentType())
                .billDate(LocalDate.now())
                .build();

        // --- STEP 1: Validate all stock BEFORE deducting anything ---
        for (BillItemRequestDto itemReq : request.getItems()) {
            Product product = productService.findActiveProductById(itemReq.getProductId());
            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw BusinessException.insufficientStock(
                        product.getEnglishName(),
                        product.getStockQuantity(),
                        itemReq.getQuantity()
                );
            }
        }

        // --- STEP 2: Deduct stock and build line items ---
        BigDecimal subTotal = BigDecimal.ZERO;

        for (BillItemRequestDto itemReq : request.getItems()) {
            Product product = productService.findActiveProductById(itemReq.getProductId());

            // Deduct stock
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());

            // Use override price if provided, otherwise use product's current price
            BigDecimal unitPrice = (itemReq.getPriceOverride() != null)
                    ? itemReq.getPriceOverride()
                    : product.getSellingPrice();

            // Freeze price at billing time (snapshot)
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));

            BillItem billItem = BillItem.builder()
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .price(unitPrice)
                    .total(lineTotal)
                    .build();

            bill.addBillItem(billItem);
            subTotal = subTotal.add(lineTotal);
        }

        // --- STEP 3: Calculate GST ---
        BigDecimal gstAmount = BigDecimal.ZERO;
        if (request.getCustomerType() == CustomerType.DEALER) {
            gstAmount = subTotal
                    .multiply(BigDecimal.valueOf(gstRate))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        BigDecimal totalAmount = subTotal.add(gstAmount);

        bill.setSubTotal(subTotal.setScale(2, RoundingMode.HALF_UP));
        bill.setGstAmount(gstAmount);
        bill.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));

        // --- STEP 4: Generate unique invoice number ---
        bill.setInvoiceNumber(generateInvoiceNumber());

        // --- STEP 5: Save (cascades to bill items + updates stock via JPA) ---
        Bill savedBill = billRepository.save(bill);

        log.info("Bill created: {} | Customer: {} | Total: Rs. {} | Type: {}",
                savedBill.getInvoiceNumber(),
                savedBill.getCustomerName(),
                savedBill.getTotalAmount(),
                savedBill.getCustomerType());

        return toResponseDto(savedBill);
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public BillResponseDto getBillById(Long id) {
        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.bill(id));
        return toResponseDto(bill);
    }

    @Transactional(readOnly = true)
    public BillResponseDto getBillByInvoiceNumber(String invoiceNumber) {
        Bill bill = billRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> ResourceNotFoundException.billByInvoice(invoiceNumber));
        return toResponseDto(bill);
    }

    @Transactional(readOnly = true)
    public List<BillResponseDto> getBillsByDate(LocalDate date) {
        return billRepository.findByBillDateOrderByCreatedAtDesc(date)
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BillResponseDto> getBillsByMobile(String mobileNumber) {
        return billRepository.findByMobileNumberOrderByBillDateDesc(mobileNumber)
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    // ─── DAILY REPORT ─────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public DailyReportDto getDailyReport(LocalDate date) {
        long totalBills = billRepository.countByBillDate(date);
        BigDecimal totalSales = billRepository.sumTotalAmountByDate(date);
        BigDecimal totalGst = billRepository.sumGstAmountByDate(date);
        BigDecimal farmerSales = billRepository.sumTotalAmountByDateAndCustomerType(date, CustomerType.FARMER);
        BigDecimal dealerSales = billRepository.sumTotalAmountByDateAndCustomerType(date, CustomerType.DEALER);
        BigDecimal netSalesExcludingGst = totalSales.subtract(totalGst);

        return DailyReportDto.builder()
                .reportDate(date)
                .totalBills(totalBills)
                .totalSales(totalSales)
                .totalGst(totalGst)
                .farmerSales(farmerSales)
                .dealerSales(dealerSales)
                .netSalesExcludingGst(netSalesExcludingGst)
                .build();
    }

    // ─── INVOICE NUMBER GENERATION ────────────────────────────────────────────

    /**
     * Generates the next unique invoice number atomically.
     *
     * Format: VSS-2024-000001
     *
     * Uses a PESSIMISTIC WRITE lock on the invoice_sequence table to prevent
     * duplicate invoice numbers even when 600+ bills are created simultaneously.
     *
     * The sequence resets to 000001 at the start of each calendar year.
     */
    private String generateInvoiceNumber() {
        int currentYear = LocalDate.now().getYear();

        InvoiceSequence sequence = invoiceSequenceRepository
                .findByYearWithLock(currentYear)
                .orElseGet(() -> {
                    // First bill of the year — create a new sequence record
                    InvoiceSequence newSeq = InvoiceSequence.builder()
                            .year(currentYear)
                            .lastSequence(0L)
                            .build();
                    return invoiceSequenceRepository.save(newSeq);
                });

        long nextSeq = sequence.getLastSequence() + 1;
        sequence.setLastSequence(nextSeq);
        invoiceSequenceRepository.save(sequence);

        // Format: VSS-2024-000001
        return String.format("%s-%d-%06d", invoicePrefix, currentYear, nextSeq);
    }

    // ─── MAPPING ──────────────────────────────────────────────────────────────

    private BillResponseDto toResponseDto(Bill bill) {
        List<BillItemResponseDto> itemDtos = bill.getBillItems()
                .stream()
                .map(this::toItemResponseDto)
                .collect(Collectors.toList());

        return BillResponseDto.builder()
                .id(bill.getId())
                .invoiceNumber(bill.getInvoiceNumber())
                .customerName(bill.getCustomerName())
                .village(bill.getVillage())
                .mobileNumber(bill.getMobileNumber())
                .customerType(bill.getCustomerType())
                .gstNumber(bill.getGstNumber())
                .paymentType(bill.getPaymentType())
                .billDate(bill.getBillDate())
                .subTotal(bill.getSubTotal())
                .gstAmount(bill.getGstAmount())
                .totalAmount(bill.getTotalAmount())
                .items(itemDtos)
                .createdAt(bill.getCreatedAt())
                .build();
    }

    private BillItemResponseDto toItemResponseDto(BillItem item) {
        Product p = item.getProduct();
        return BillItemResponseDto.builder()
                .id(item.getId())
                .productId(p.getId())
                .productEnglishName(p.getEnglishName())
                .productTeluguName(p.getTeluguName())
                .companyName(p.getCompanyName())
                .lotNo(p.getLotNo())
                .variety(p.getVariety())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .total(item.getTotal())
                .build();
    }
}
