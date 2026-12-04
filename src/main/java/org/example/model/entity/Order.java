package org.example.model.entity;

import java.time.LocalDateTime;
import java.util.List;
import org.example.model.enums.OrderStatus;
import org.example.model.exception.AlreadyPaidException;
import org.example.model.vo.AddressDetails;
import org.example.model.vo.Money;
import org.example.model.vo.OrderItem;

/** An order; it copies items, prices and address at the moment it is placed. */
public class Order {

    private final String id;
    private final String customerId;
    private final List<OrderItem> items;
    private final AddressDetails shippingAddress;
    private final Money totalAmount;
    private final LocalDateTime createdAt;
    private OrderStatus status = OrderStatus.UNPAID;

    private Order(String id, String customerId, List<OrderItem> items, AddressDetails shippingAddress,
                  LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.items = List.copyOf(items);
        this.shippingAddress = shippingAddress;
        this.totalAmount = items.stream().map(OrderItem::subtotal).reduce(Money.ZERO, Money::plus);
        this.createdAt = createdAt;
    }

    public static Order place(String id, Cart cart, AddressDetails shippingAddress, LocalDateTime now) {
        cart.ensureReadyForCheckout();
        List<OrderItem> copied = cart.getItems().stream()
                .map(item -> new OrderItem(item.getProduct().getId(), item.getProduct().getName(),
                        item.getProduct().getPrice(), item.getQuantity()))
                .toList();
        return new Order(id, cart.getCustomerId(), copied, shippingAddress, now);
    }

    public void ensurePayable() {
        if (status == OrderStatus.PAID) {
            throw new AlreadyPaidException();
        }
    }

    public boolean acceptsAmount(Money paidAmount) {
        return totalAmount.compareTo(paidAmount) == 0;
    }

    public void markPaid() {
        this.status = OrderStatus.PAID;
    }

    public boolean belongsTo(String userId) {
        return customerId.equals(userId);
    }

    public boolean containsProduct(String productId) {
        return items.stream().anyMatch(item -> item.productId().equals(productId));
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public AddressDetails getShippingAddress() {
        return shippingAddress;
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
