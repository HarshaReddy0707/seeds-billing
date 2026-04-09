package com.venkataSai.seeds.enums;

/**
 * Customer type determines GST applicability.
 * FARMER  → No GST applied (retail farmer purchase)
 * DEALER  → GST applied (wholesale / B2B transaction)
 */
public enum CustomerType {
    FARMER,
    DEALER
}
