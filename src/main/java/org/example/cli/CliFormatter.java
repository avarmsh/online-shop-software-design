package org.example.cli;

import java.time.format.DateTimeFormatter;
import java.util.List;
import org.example.model.entity.Address;
import org.example.model.entity.Cart;
import org.example.model.entity.CartItem;
import org.example.model.entity.InventoryLogEntry;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.entity.Product;
import org.example.model.vo.AddressDetails;
import org.example.model.vo.AdminPaymentView;
import org.example.model.vo.OrderItem;
import org.example.model.vo.Profile;
import org.example.model.vo.PublicReview;

/** Turns objects into readable text for printing. */
public final class CliFormatter {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private CliFormatter() {
    }

    public static String reviewLine(PublicReview review) {
        return review.rating() + "/5 | " + review.authorAlias() + " | " + review.comment()
                + " (" + TIME.format(review.createdAt()) + ")";
    }

    public static String cartLine(CartItem item) {
        return item.getProduct().getName() + " x " + item.getQuantity().value()
                + " @ " + item.getProduct().getPrice() + " = " + item.subtotal();
    }

    public static String cartSummary(Cart cart) {
        if (cart.isEmpty()) {
            return "Your cart is empty.";
        }
        List<String> lines = cart.getItems().stream().map(CliFormatter::cartLine).toList();
        return joinLines(lines) + "\nItems: " + cart.itemCount() + " | Total: " + cart.totalPrice();
    }

    public static String addressLine(Address address) {
        AddressDetails d = address.getDetails();
        return d.title() + " - " + d.city() + ", " + d.addressLine()
                + (address.isDefaultAddress() ? " (default)" : "");
    }

    public static String addressText(AddressDetails d) {
        return d.recipientName() + " (" + d.phone() + "), " + d.country() + ", " + d.city() + ", "
                + d.addressLine() + ", " + d.postalCode();
    }

    public static String orderLine(Order order) {
        return order.getId() + " | " + TIME.format(order.getCreatedAt()) + " | " + order.getTotalAmount()
                + " | " + order.getStatus();
    }

    public static String orderDetails(Order order) {
        List<String> lines = order.getItems().stream().map(CliFormatter::orderItemLine).toList();
        return "Order " + order.getId() + " (" + order.getStatus() + ")\n"
                + joinLines(lines) + "\n"
                + "Address: " + addressText(order.getShippingAddress()) + "\n"
                + "Total: " + order.getTotalAmount() + "\n"
                + "Placed: " + TIME.format(order.getCreatedAt());
    }

    public static String paymentReceipt(Payment payment) {
        return "Payment " + payment.getId() + ": " + payment.getStatus() + ", amount "
                + payment.getAmount() + ", reference " + dash(payment.getGatewayReference());
    }

    public static String adminPaymentLine(AdminPaymentView payment) {
        return payment.paymentId() + " | " + payment.status() + " | " + payment.amount()
                + " | " + TIME.format(payment.createdAt());
    }

    public static String profileText(Profile profile) {
        return "Name: " + profile.fullName() + "\n"
                + "Email: " + dash(profile.email().orElse("")) + "\n"
                + "Mobile: " + dash(profile.phone().orElse("")) + "\n"
                + "Role: " + profile.role() + "\n"
                + "Member since: " + TIME.format(profile.createdAt());
    }

    public static String logLine(InventoryLogEntry entry) {
        return TIME.format(entry.getCreatedAt()) + " | product " + entry.getProductId() + " | "
                + entry.getReason() + " | " + (entry.getChange() > 0 ? "+" : "") + entry.getChange()
                + " (" + entry.getStockBefore() + " -> " + entry.getStockAfter() + ") | source "
                + entry.getSourceId();
    }

    public static String joinLines(List<String> lines) {
        return String.join("\n", lines);
    }

    private static String orderItemLine(OrderItem item) {
        return item.productName() + " x " + item.quantity().value() + " @ " + item.unitPrice()
                + " = " + item.subtotal();
    }

    static String ratingText(Product product) {
        return product.getRatingCount() == 0
                ? "no ratings yet"
                : String.format("%.1f/5 (%d)", product.averageRating(), product.getRatingCount());
    }

    static String dash(String text) {
        return text == null || text.isBlank() ? "-" : text;
    }
}
