package org.example.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.entity.Address;
import org.example.model.entity.Cart;
import org.example.model.entity.Customer;
import org.example.model.entity.Order;
import org.example.model.enums.OrderStatus;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.NotFoundException;

/** Placing orders, order history and the admin's view of orders. */
public class OrderService implements OrderLookup, PurchaseHistory {

    private final UserService userService;
    private final CartProvider cartProvider;
    private final Map<String, Order> orders = new LinkedHashMap<>();
    private final IdGenerator ids = new IdGenerator("O");

    public OrderService(UserService userService, CartProvider cartProvider) {
        this.userService = userService;
        this.cartProvider = cartProvider;
    }

    public Cart verifyCartReadyForCheckout(String sessionId) {
        userService.requireCustomer(sessionId);
        Cart cart = cartProvider.getCart(sessionId);
        cart.ensureReadyForCheckout();
        return cart;
    }

    public Order checkout(String sessionId, String addressId) {
        Cart cart = verifyCartReadyForCheckout(sessionId);
        Customer customer = userService.requireCustomer(sessionId);
        Address address = customer.getAddressBook().get(addressId);
        Order order = Order.place(ids.next(), cart, address.getDetails(), LocalDateTime.now());
        orders.put(order.getId(), order);
        cartProvider.clearCart(sessionId);
        return order;
    }

    public List<Order> getOrdersOf(String sessionId) {
        Customer customer = userService.requireCustomer(sessionId);
        return orders.values().stream().filter(o -> o.belongsTo(customer.getId())).toList();
    }

    @Override
    public Order getOrderOf(String sessionId, String orderId) {
        Customer customer = userService.requireCustomer(sessionId);
        Order order = getOrder(orderId);
        if (!order.belongsTo(customer.getId())) {
            throw new AccessDeniedException("You can only see your own orders");
        }
        return order;
    }

    @Override
    public boolean hasPurchased(String customerId, String productId) {
        return orders.values().stream()
                .anyMatch(o -> o.belongsTo(customerId)
                        && o.getStatus() == OrderStatus.PAID
                        && o.containsProduct(productId));
    }

    public List<Order> getAllOrders(String sessionId, Optional<OrderStatus> statusFilter) {
        userService.requireAdmin(sessionId);
        return orders.values().stream()
                .filter(o -> statusFilter.map(status -> o.getStatus() == status).orElse(true))
                .toList();
    }

    @Override
    public Order getOrderForAdmin(String sessionId, String orderId) {
        userService.requireAdmin(sessionId);
        return getOrder(orderId);
    }

    private Order getOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new NotFoundException("Order", orderId);
        }
        return order;
    }
}