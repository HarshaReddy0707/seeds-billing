package com.venkataSai.seeds.exception;

/**
 * Thrown for business rule violations:
 * - Insufficient stock
 * - Missing GST number for dealers
 * - Duplicate product entries
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public static BusinessException insufficientStock(String productName, int available, int requested) {
        return new BusinessException(
            String.format("Insufficient stock for '%s'. Available: %d, Requested: %d",
                productName, available, requested)
        );
    }

    public static BusinessException gstNumberRequired() {
        return new BusinessException("GST number is required for DEALER customers");
    }

    public static BusinessException duplicateProduct(String name, String company) {
        return new BusinessException(
            String.format("Product '%s' from '%s' already exists", name, company)
        );
    }
}
