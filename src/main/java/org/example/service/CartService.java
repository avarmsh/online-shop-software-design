package org.example.service;

import java.util.HashMap;
import java.util.Map;
import org.example.model.entity.Cart;
import org.example.model.entity.CartItem;
import org.example.model.entity.Customer;
import org.example.model.vo.Quantity;

/** Keeps the carts and the operations on them. */
public class CartService implements CartProvider {

    private final UserService userService;
    private final ProductLookup productLookup;
    private final Map<String, Cart> cartsByCustomer = new HashMap<>();

    public CartService(UserService userService, ProductLookup productLookup) {
        this.userService = userService;
        this.productLookup = productLookup;
    }

    @Override
    public Cart getCart(String sessionId) {
        Customer customer = userService.requireCustomer(sessionId);
        return cartsByCustomer.computeIfAbsent(customer.getId(), Cart::new);
    }

    public CartItem addProduct(String sessionId, String productId, int quantity) {
        Cart cart = getCart(sessionId);
        return cart.addProduct(productLookup.getActiveProduct(productId), Quantity.of(quantity));
    }

    public void changeQuantity(String sessionId, String productId, int newQuantity) {
        getCart(sessionId).changeQuantity(productId, Quantity.of(newQuantity));
    }

    public void removeProduct(String sessionId, String productId) {
        getCart(sessionId).removeProduct(productId);
    }

    @Override
    public void clearCart(String sessionId) {
        getCart(sessionId).clear();
    }
}