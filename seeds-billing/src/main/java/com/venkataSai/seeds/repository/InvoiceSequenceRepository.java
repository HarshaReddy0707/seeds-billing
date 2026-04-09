package com.venkataSai.seeds.repository;

import com.venkataSai.seeds.model.InvoiceSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InvoiceSequenceRepository extends JpaRepository<InvoiceSequence, Integer> {

    /**
     * Fetch the sequence for the current year with a PESSIMISTIC WRITE lock.
     * This ensures that during peak season (600–700 bills/day), concurrent
     * bill creation does not generate duplicate invoice numbers.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM InvoiceSequence s WHERE s.year = :year")
    Optional<InvoiceSequence> findByYearWithLock(@Param("year") int year);
}
