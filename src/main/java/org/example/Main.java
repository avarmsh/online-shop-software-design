package org.example;

import org.example.cli.CliApplication;
import org.example.cli.ConsoleIO;
import org.example.cli.ServiceBundle;
import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.InMemoryNotificationService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordResetService;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.SessionService;
import org.example.service.SimulatedPaymentGateway;
import org.example.service.UserService;

/** Entry point: builds the services, loads sample data and runs the program. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SessionService sessions = new SessionService();
        UserService users = new UserService(sessions);
        InMemoryNotificationService notifications = new InMemoryNotificationService();
        AuthService auth = new AuthService(users, sessions);
        PasswordResetService passwordReset = new PasswordResetService(users, notifications);
        AddressService addresses = new AddressService(users);
        ProductService products = new ProductService(users);
        CartService carts = new CartService(users, products);
        OrderService orders = new OrderService(users, carts);
        InventoryService inventory = new InventoryService(users, products, products);
        PaymentService payments = new PaymentService(orders, products, inventory);
        ReviewService reviews = new ReviewService(users, products, orders);

        SampleData.load(users, sessions, products);

        ServiceBundle services = new ServiceBundle(users, auth, passwordReset, addresses, products, products, carts,
                orders, payments, reviews, inventory, notifications, new SimulatedPaymentGateway());
        ConsoleIO io = new ConsoleIO(System.in, System.out);
        io.println("Sample accounts: " + SampleData.ADMIN_ID_HINT + " / Admin12345 (admin), "
                + SampleData.CUSTOMER_ID_HINT + " / Customer123 (customer)");
        new CliApplication(io, services).run();
    }
}