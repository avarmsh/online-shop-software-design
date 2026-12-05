package org.example.service;

import org.example.model.entity.Cart;

/** What the order service needs from the carts: read the cart and empty it after checkout. */
public interface CartProvider {

    Cart getCart(String sessionId);

    void clearCart(String sessionId);
}