package org.example.cli;

import java.util.List;
import java.util.Optional;
import org.example.model.entity.Address;
import org.example.model.entity.CartItem;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.entity.Product;
import org.example.model.enums.OrderStatus;
import org.example.service.SimulatedPaymentGateway;

/** Cart, checkout, payment, orders and reviews. */
public class ShoppingCli {

    private final ConsoleIO io;
    private final ServiceBundle services;
    private final SessionContext context;

    public ShoppingCli(ConsoleIO io, ServiceBundle services, SessionContext context) {
        this.io = io;
        this.services = services;
        this.context = context;
    }

    public void manageCart() {
        new Menu("My cart", "Back")
                .add("Show cart", this::showCart)
                .add("Add product", this::addProduct)
                .add("Change quantity", this::changeQuantity)
                .add("Remove product", this::removeProduct)
                .add("Clear cart", this::clearCart)
                .add("Checkout", this::checkout)
                .runLoop(io);
    }

    private void showCart() {
        io.println(CliFormatter.cartSummary(services.carts().getCart(context.sessionId())));
    }

    private void addProduct() {
        Optional<Product> product = io.choose("Which product?", services.products().getActiveProducts(),
                Product::getName);
        if (product.isPresent()) {
            int quantity = io.promptInt("Quantity");
            services.carts().addProduct(context.sessionId(), product.get().getId(), quantity);
            io.println("The product was added to your cart.");
        }
    }

    private void changeQuantity() {
        Optional<CartItem> item = chooseCartItem("Change the quantity of which product?");
        if (item.isPresent()) {
            int quantity = io.promptInt("New quantity");
            services.carts().changeQuantity(context.sessionId(), item.get().getProduct().getId(), quantity);
            io.println("The quantity was changed.");
        }
    }

    private void removeProduct() {
        Optional<CartItem> item = chooseCartItem("Remove which product?");
        if (item.isPresent()) {
            services.carts().removeProduct(context.sessionId(), item.get().getProduct().getId());
            io.println("The product was removed.");
        }
    }

    private void clearCart() {
        if (io.confirm("Remove all products from your cart?")) {
            services.carts().clearCart(context.sessionId());
            io.println("Your cart is empty now.");
        }
    }

    private Optional<CartItem> chooseCartItem(String title) {
        return io.choose(title, services.carts().getCart(context.sessionId()).getItems(),
                CliFormatter::cartLine);
    }

    public void checkout() {
        var cart = services.orders().verifyCartReadyForCheckout(context.sessionId());
        List<Address> addresses = services.addresses().listAddresses(context.sessionId());
        if (addresses.isEmpty()) {
            io.println("Please add an address first (My addresses).");
            return;
        }
        io.println(CliFormatter.cartSummary(cart));
        Optional<Address> address = io.choose("Shipping address:", addresses, CliFormatter::addressLine);
        if (address.isEmpty() || !io.confirm("Place the order?")) {
            io.println("The order was not placed.");
            return;
        }
        Order order = services.orders().checkout(context.sessionId(), address.get().getId());
        io.println("Order placed.\n" + CliFormatter.orderDetails(order));
        if (io.confirm("Pay now?")) {
            payOrder(order);
        }
    }

    public void manageOrders() {
        List<Order> orders = services.orders().getOrdersOf(context.sessionId());
        if (orders.isEmpty()) {
            io.println("You have no orders yet.");
            return;
        }
        io.choose("Your orders:", orders, CliFormatter::orderLine).ifPresent(this::showOrder);
    }

    private void showOrder(Order order) {
        io.println(CliFormatter.orderDetails(order));
        services.payments().getPaymentsOf(context.sessionId(), order.getId())
                .forEach(p -> io.println("  " + CliFormatter.paymentReceipt(p)));
        if (order.getStatus() == OrderStatus.UNPAID && io.confirm("Pay this order now?")) {
            payOrder(order);
        }
    }

    private void payOrder(Order order) {
        chooseSimulatedAnswer();
        Payment payment = services.payments().pay(context.sessionId(), order.getId(), services.gateway());
        io.println(CliFormatter.paymentReceipt(payment));
        if (payment.isSuccessful()) {
            io.println("Thank you! Your order is paid.");
        } else {
            io.println("The payment failed. Your order is still unpaid; you can try again.");
        }
    }

    private void chooseSimulatedAnswer() {
        if (services.gateway() instanceof SimulatedPaymentGateway simulated) {
            io.choose("Simulated gateway answer:", List.of(SimulatedPaymentGateway.Scenario.values()),
                            SimulatedPaymentGateway.Scenario::name)
                    .ifPresent(simulated::setScenario);
        }
    }

    public void writeReview() {
        Optional<Product> product = io.choose("Review which product?", services.products().getActiveProducts(),
                Product::getName);
        if (product.isPresent()) {
            int rating = io.promptInt("Rating (1-5)");
            String comment = io.prompt("Your review");
            services.reviews().addReview(context.sessionId(), product.get().getId(), rating, comment);
            io.println("Thank you! Your review was saved.");
        }
    }
}
