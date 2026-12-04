package org.example.model.entity;

import org.example.model.vo.Money;
import org.example.model.vo.Quantity;

/** One cart row: a product and a quantity. */
public class CartItem {

    private final Product product;
    private Quantity quantity;

    public CartItem(Product product, Quantity quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    /** Price is always taken from the product, never from the user. */
    public Money subtotal() {
        return product.getPrice().times(quantity.value());
    }

    public void changeQuantity(Quantity newQuantity) {
        this.quantity = newQuantity;
    }

    public Product getProduct() {
        return product;
    }

    public Quantity getQuantity() {
        return quantity;
    }
}
