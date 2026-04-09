package com.venkataSai.seeds.repository;

import com.venkataSai.seeds.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find all active (non-deleted) products.
     * Used for the product listing API.
     */
    List<Product> findByIsActiveTrueOrderByEnglishNameAsc();

    /**
     * Find active product by ID.
     * Prevents operating on soft-deleted products.
     */
    Optional<Product> findByIdAndIsActiveTrue(Long id);

    /**
     * Search products by English or Telugu name.
     * Useful for the billing screen when the owner types a product name.
     */
    @Query("""
            SELECT p FROM Product p
            WHERE p.isActive = true
            AND (LOWER(p.englishName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR p.teluguName LIKE CONCAT('%', :keyword, '%')
                 OR LOWER(p.companyName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(p.variety) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY p.englishName ASC
            """)
    List<Product> searchProducts(@Param("keyword") String keyword);

    /**
     * Check if a product with the given name and company already exists.
     * Prevents duplicate entries.
     */
    boolean existsByEnglishNameIgnoreCaseAndCompanyNameIgnoreCaseAndIsActiveTrue(
            String englishName, String companyName);
}
