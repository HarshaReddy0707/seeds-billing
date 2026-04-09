package com.venkataSai.seeds.exception;

/**
 * Thrown when a requested resource (Product, Bill) is not found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException product(Long id) {
        return new ResourceNotFoundException("Product not found with ID: " + id);
    }

    public static ResourceNotFoundException bill(Long id) {
        return new ResourceNotFoundException("Bill not found with ID: " + id);
    }

    public static ResourceNotFoundException billByInvoice(String invoiceNumber) {
        return new ResourceNotFoundException("Bill not found with invoice number: " + invoiceNumber);
    }
}
