package org.example.service;

import org.example.model.entity.Product;

/** Finding one product by its id (used by carts, reviews and the stock). */
public interface ProductLookup {

    /** A product that customers can see and buy. */
    Product getActiveProduct(String productId);

    /** Any product, also an inactive one. */
    Product getProduct(String productId);
}