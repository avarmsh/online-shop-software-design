package org.example.model.entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.example.model.exception.EmptyCartException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.UnavailableProductException;
import org.example.model.vo.Money;
import org.example.model.vo.Quantity;

/** The cart of one customer; it has at most one item per product. */
public class Cart {

    private final String customerId;
    private final Map<String, CartItem> items = new LinkedHashMap<>();

    public Cart(String customerId) {
        this.customerId = customerId;
    }

    public CartItem addProduct(Product product, Quantity quantity) {
        Optional<CartItem> existing = findItem(product.getId());
        Quantity target = existing.map(item -> item.getQuantity().plus(quantity)).orElse(quantity);
        product.ensureStockFor(target);
        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.changeQuantity(target);
            return item;
        }
        CartItem item = new CartItem(product, quantity);
        items.put(product.getId(), item);
        return item;
    }

    public void changeQuantity(String productId, Quantity newQuantity) {
        CartItem item = getItem(productId);
        item.getProduct().ensureStockFor(newQuantity);
        item.changeQuantity(newQuantity);
    }

    public void removeProduct(String productId) {
        getItem(productId);
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    /** Checkout needs a non-empty cart and only available, active products. */
    public void ensureReadyForCheckout() {
        if (items.isEmpty()) {
            throw new EmptyCartException();
        }
        String unavailable = items.values().stream()
                .filter(item -> !item.getProduct().isAvailableFor(item.getQuantity()))
                .map(item -> item.getProduct().getName())
                .collect(Collectors.joining(", "));
        if (!unavailable.isEmpty()) {
            throw new UnavailableProductException(unavailable);
        }
    }

    public Money totalPrice() {
        return items.values().stream().map(CartItem::subtotal).reduce(Money.ZERO, Money::plus);
    }

    public int itemCount() {
        return items.values().stream().mapToInt(item -> item.getQuantity().value()).sum();
    }

    private CartItem getItem(String productId) {
        return findItem(productId).orElseThrow(() -> new NotFoundException("Cart item", productId));
    }

    private Optional<CartItem> findItem(String productId) {
        return Optional.ofNullable(items.get(productId));
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public String getCustomerId() {
        return customerId;
    }
}
