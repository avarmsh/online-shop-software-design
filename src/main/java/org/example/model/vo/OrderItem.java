package org.example.model.vo;

/** A copy of one cart row inside an order (product name and price at the time of purchase). */
public record OrderItem(String productId, String productName, Money unitPrice, Quantity quantity) {

    public Money subtotal() {
        return unitPrice.times(quantity.value());
    }
}
