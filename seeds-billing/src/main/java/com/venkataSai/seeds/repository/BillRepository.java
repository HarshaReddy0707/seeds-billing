package com.venkataSai.seeds.repository;

import com.venkataSai.seeds.enums.CustomerType;
import com.venkataSai.seeds.model.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {

    Optional<Bill> findByInvoiceNumber(String invoiceNumber);

    /**
     * Get all bills for a specific date (used in daily reports).
     */
    List<Bill> findByBillDateOrderByCreatedAtDesc(LocalDate billDate);

    /**
     * Count bills created on a specific date.
     */
    long countByBillDate(LocalDate billDate);

    /**
     * Total sales for a given date.
     */
    @Query("""
            SELECT COALESCE(SUM(b.totalAmount), 0)
            FROM Bill b
            WHERE b.billDate = :date
            """)
    BigDecimal sumTotalAmountByDate(@Param("date") LocalDate date);

    /**
     * Total GST collected on a given date.
     */
    @Query("""
            SELECT COALESCE(SUM(b.gstAmount), 0)
            FROM Bill b
            WHERE b.billDate = :date
            """)
    BigDecimal sumGstAmountByDate(@Param("date") LocalDate date);

    /**
     * Total sales by customer type on a given date.
     * Used to split farmer vs dealer sales in daily reports.
     */
    @Query("""
            SELECT COALESCE(SUM(b.totalAmount), 0)
            FROM Bill b
            WHERE b.billDate = :date
            AND b.customerType = :customerType
            """)
    BigDecimal sumTotalAmountByDateAndCustomerType(
            @Param("date") LocalDate date,
            @Param("customerType") CustomerType customerType);

    /**
     * Find bills by customer mobile number.
     * Useful for tracking credit customers.
     */
    List<Bill> findByMobileNumberOrderByBillDateDesc(String mobileNumber);

    /**
     * Find all credit bills (unpaid) — for future credit management.
     */
    @Query("""
            SELECT b FROM Bill b
            WHERE b.paymentType = 'CREDIT'
            ORDER BY b.billDate DESC
            """)
    List<Bill> findAllCreditBills();
}
