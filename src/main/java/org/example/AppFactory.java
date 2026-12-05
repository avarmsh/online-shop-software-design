package org.example;

import java.util.Optional;
import org.example.cli.ServiceBundle;
import org.example.service.AccessGuard;
import org.example.service.AccessService;
import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.InMemoryNotificationService;
import org.example.service.InMemoryUserRepository;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordResetService;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.SessionService;
import org.example.service.SimulatedPaymentGateway;
import org.example.service.UserRepository;
import org.example.service.UserService;

/**
 * Composition root: the only place that knows the concrete classes and how they are connected.
 * Main and the integration tests both build the services here, so the tests check the real wiring.
 */
public final class AppFactory {

    private AppFactory() {
    }

    public static ServiceBundle createServices(boolean loadSampleData) {
        // Order matters: the repository and the session service first, then the access guard
        // (which reads both), then UserService (which needs the repository and the guard).
        SessionService sessions = new SessionService();
        UserRepository userRepository = new InMemoryUserRepository();
        AccessGuard access = new AccessService(sessions, userRepository);
        UserService users = new UserService(userRepository, access);
        InMemoryNotificationService notifications = new InMemoryNotificationService();
        AuthService auth = new AuthService(userRepository, sessions);
        PasswordResetService passwordReset = new PasswordResetService(userRepository, notifications);
        AddressService addresses = new AddressService(access);
        ProductService products = new ProductService(access);
        CartService carts = new CartService(access, products);
        OrderService orders = new OrderService(access, carts);
        InventoryService inventory = new InventoryService(access, products, products);
        PaymentService payments = new PaymentService(orders, inventory);
        ReviewService reviews = new ReviewService(access, userRepository, products, orders);
        SimulatedPaymentGateway gateway = new SimulatedPaymentGateway();

        if (loadSampleData) {
            SampleData.load(users, sessions, products);
        }

        return new ServiceBundle(users, access, auth, passwordReset, addresses, products, products, carts,
                orders, payments, reviews, inventory, notifications, gateway, Optional.of(gateway));
    }
}