package org.example.service;

/** Tells whether a customer has bought a product (used by reviews). */
public interface PurchaseHistory {

    boolean hasPurchased(String customerId, String productId);
}