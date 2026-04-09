package com.venkataSai.seeds.controller;

import com.venkataSai.seeds.dto.*;
import com.venkataSai.seeds.service.BillingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for all billing operations.
 *
 * Base URL: /api/bills
 *
 * Endpoints:
 *   POST  /api/bills                          → Create a new bill
 *   GET   /api/bills/{id}                     → Get bill by ID
 *   GET   /api/bills/invoice/{invoiceNumber}  → Get bill by invoice number
 *   GET   /api/bills/date/{date}              → All bills on a date
 *   GET   /api/bills/customer/{mobile}        → Bills for a mobile number
 *   GET   /api/bills/report/daily             → Daily report (today)
 *   GET   /api/bills/report/daily?date=       → Daily report for specific date
 */
@RestController
@RequestMapping("/bills")
@CrossOrigin(origins = "*")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    /**
     * Create a new bill.
     * POST /api/bills
     *
     * This is the most critical API — used 600–700 times daily during peak season.
     * Stock is reduced and invoice number is generated atomically.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BillResponseDto>> createBill(
            @Valid @RequestBody BillRequestDto request) {
        BillResponseDto bill = billingService.createBill(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(bill,
                        "Bill created successfully. Invoice: " + bill.getInvoiceNumber()));
    }

    /**
     * Get a bill by its database ID.
     * GET /api/bills/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BillResponseDto>> getBillById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(billingService.getBillById(id)));
    }

    /**
     * Get a bill by its invoice number (e.g., VSS-2024-000001).
     * GET /api/bills/invoice/VSS-2024-000001
     *
     * This is the most user-friendly way to look up a bill —
     * the shop owner can read the invoice number from the printout.
     */
    @GetMapping("/invoice/{invoiceNumber}")
    public ResponseEntity<ApiResponse<BillResponseDto>> getBillByInvoiceNumber(
            @PathVariable String invoiceNumber) {
        return ResponseEntity.ok(ApiResponse.success(
                billingService.getBillByInvoiceNumber(invoiceNumber)));
    }

    /**
     * Get all bills for a specific date.
     * GET /api/bills/date/2024-04-09
     */
    @GetMapping("/date/{date}")
    public ResponseEntity<ApiResponse<List<BillResponseDto>>> getBillsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<BillResponseDto> bills = billingService.getBillsByDate(date);
        return ResponseEntity.ok(ApiResponse.success(bills,
                bills.size() + " bills found for " + date));
    }

    /**
     * Get all bills for a customer's mobile number.
     * Useful for credit customers — shows their full purchase history.
     * GET /api/bills/customer/9876543210
     */
    @GetMapping("/customer/{mobileNumber}")
    public ResponseEntity<ApiResponse<List<BillResponseDto>>> getBillsByMobile(
            @PathVariable String mobileNumber) {
        List<BillResponseDto> bills = billingService.getBillsByMobile(mobileNumber);
        return ResponseEntity.ok(ApiResponse.success(bills,
                bills.size() + " bills found for mobile: " + mobileNumber));
    }

    /**
     * Get daily sales report.
     *
     * Today's report:
     *   GET /api/bills/report/daily
     *
     * Specific date:
     *   GET /api/bills/report/daily?date=2024-04-09
     */
    @GetMapping("/report/daily")
    public ResponseEntity<ApiResponse<DailyReportDto>> getDailyReport(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        LocalDate reportDate = (date != null) ? date : LocalDate.now();
        DailyReportDto report = billingService.getDailyReport(reportDate);
        return ResponseEntity.ok(ApiResponse.success(report,
                "Daily report for " + reportDate));
    }
}
