package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.entity.Product;
import org.example.model.enums.OrderStatus;
import org.example.model.enums.ProductSortOption;
import org.example.model.enums.StockChangeReason;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.AlreadyPaidException;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.DuplicateException;
import org.example.model.exception.EmptyCartException;
import org.example.model.exception.InsufficientStockException;
import org.example.model.exception.InvalidQuantityException;
import org.example.model.exception.NegativeStockException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.PaymentMismatchException;
import org.example.model.exception.PurchaseRequiredException;
import org.example.model.exception.UnavailableProductException;
import org.example.model.exception.ValidationException;
import org.example.model.vo.AddressDetails;
import org.example.model.vo.AdminPaymentView;
import org.example.model.vo.Money;
import org.example.model.vo.ProductDetails;
import org.example.model.vo.ProductFilter;
import org.example.model.vo.PublicReview;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Scenario checks of the Service layer (title format: scenario | expected result). */
class ScenarioCheckTest {

    private static final String PASSWORD = "Passw0rdX";
    private SessionService sessions;
    private UserService users;
    private InMemoryNotificationService notifications;
    private AuthService auth;
    private PasswordResetService passwordReset;
    private AccessGuard access;
    private AddressService addresses;
    private ProductService products;
    private CartService carts;
    private OrderService orders;
    private InventoryService inventory;
    private PaymentService payments;
    private ReviewService reviews;
    private SimulatedPaymentGateway gateway;

    private String adminSession;
    private Product laptop;
    private Product phone;

    @BeforeEach
    void setUp() {
        sessions = new SessionService();
        UserRepository userRepository = new InMemoryUserRepository();
        access = new AccessService(sessions, userRepository);
        users = new UserService(userRepository, access);
        notifications = new InMemoryNotificationService();
        auth = new AuthService(userRepository, sessions);
        passwordReset = new PasswordResetService(userRepository, notifications);
        addresses = new AddressService(access);
        products = new ProductService(access);
        carts = new CartService(access, products);
        orders = new OrderService(access, carts);
        inventory = new InventoryService(access, products, products);
        payments = new PaymentService(orders, inventory);
        reviews = new ReviewService(access, userRepository, products, orders);
        gateway = new SimulatedPaymentGateway();

        users.registerAdmin("Shop Admin", "admin@shop.com", "", "Admin12345");
        adminSession = auth.login("admin@shop.com", "Admin12345").getId();
        String categoryId = products.createCategory(adminSession, "Digital").getId();        laptop = products.createProduct(adminSession, details("Laptop", 1000, 5, categoryId));
        phone = products.createProduct(adminSession, details("Phone", 500, 10, categoryId));
    }
    // ---------- helpers ----------

    private ProductDetails details(String name, long price, int stock, String categoryId) {
        return new ProductDetails(name, "A " + name, "Acme", Money.of(price), stock, categoryId, List.of());
    }

    private AddressDetails sampleAddress() {
        return AddressDetails.of("Home", "Ali Rezai", "09121234567", "Iran", "Tehran", "Valiasr St 1", "1234567890");
    }

    private String loginNewCustomer(String email) {
        users.registerCustomer("Ali Rezai", email, "", PASSWORD);
        return auth.login(email, PASSWORD).getId();
    }

    private Order placeOrder(String session, Product product, int quantity) {
        String addressId = addresses.addAddress(session, sampleAddress(), true).getId();
        carts.addProduct(session, product.getId(), quantity);
        return orders.checkout(session, addressId);
    }

    private Order placeAndPay(String session, Product product, int quantity) {
        Order order = placeOrder(session, product, quantity);
        payments.pay(session, order.getId(), gateway);
        return order;
    }

    private String tokenFromLastMessage() {
        String message = notifications.sentMessages().get(notifications.sentMessages().size() - 1);
        return message.substring(message.indexOf("token=") + "token=".length()).trim();
    }

    // ---------- registration and login ----------

    @Test
    @DisplayName("Register with email only and login with it | success")
    void registerWithEmailOnly() {
        users.registerCustomer("Ali Rezai", "ali@x.com", "", PASSWORD);
        assertNotNull(auth.login("ali@x.com", PASSWORD));
    }

    @Test
    @DisplayName("Register with mobile only and login with it | success")
    void registerWithPhoneOnly() {
        users.registerCustomer("Ali Rezai", "", "09121234567", PASSWORD);
        assertNotNull(auth.login("09121234567", PASSWORD));
    }

    @Test
    @DisplayName("Register without email and without mobile | ValidationException")
    void registerWithoutContact() {
        assertThrows(ValidationException.class, () -> users.registerCustomer("Ali Rezai", "", "", PASSWORD));
    }

    @Test
    @DisplayName("Register with a duplicate email | DuplicateException")
    void registerDuplicateEmail() {
        users.registerCustomer("Ali Rezai", "ali@x.com", "", PASSWORD);
        assertThrows(DuplicateException.class, () -> users.registerCustomer("Sara N", "ALI@x.com", "", PASSWORD));
    }

    @Test
    @DisplayName("Register with a duplicate mobile number | DuplicateException")
    void registerDuplicatePhone() {
        users.registerCustomer("Ali Rezai", "", "09121234567", PASSWORD);
        assertThrows(DuplicateException.class, () -> users.registerCustomer("Sara N", "", "0912 123 4567", PASSWORD));
    }

    @Test
    @DisplayName("Login with a wrong password | AuthenticationException")
    void loginWithWrongPassword() {
        users.registerCustomer("Ali Rezai", "ali@x.com", "", PASSWORD);
        assertThrows(AuthenticationException.class, () -> auth.login("ali@x.com", "WrongPass1"));
    }

    @Test
    @DisplayName("Login opens a session and logout closes it | success")
    void loginAndLogout() {
        String session = loginNewCustomer("ali@x.com");
        assertTrue(auth.isSessionActive(session));
        auth.logout(session);
        assertFalse(auth.isSessionActive(session));
    }

    @Test
    @DisplayName("Use services after logout | AuthenticationException")
    void useServicesAfterLogout() {
        String session = loginNewCustomer("ali@x.com");
        auth.logout(session);
        assertThrows(AuthenticationException.class, () -> carts.getCart(session));
    }

    @Test
    @DisplayName("Customer asks for the stock of the warehouse | AccessDeniedException")
    void customerViewsStock() {
        String session = loginNewCustomer("ali@x.com");
        assertThrows(AccessDeniedException.class, () -> inventory.viewStock(session));
    }

    // ---------- password recovery ----------

    @Test
    @DisplayName("Recover password with a valid link and login with the new password | success")
    void recoverPassword() {
        users.registerCustomer("Ali Rezai", "ali@x.com", "", PASSWORD);
        passwordReset.requestPasswordReset("ali@x.com");
        passwordReset.resetPassword(tokenFromLastMessage(), "NewPass123");
        assertNotNull(auth.login("ali@x.com", "NewPass123"));
        assertThrows(AuthenticationException.class, () -> auth.login("ali@x.com", PASSWORD));
    }

    @Test
    @DisplayName("Recover password with an expired token | ValidationException")
    void recoverPasswordExpired() {
        users.registerCustomer("Ali Rezai", "ali@x.com", "", PASSWORD);
        passwordReset.requestPasswordReset("ali@x.com");
        String token = tokenFromLastMessage();
        assertThrows(ValidationException.class,
                () -> passwordReset.resetPassword(token, "NewPass123", LocalDateTime.now().plusMinutes(31)));
    }

    @Test
    @DisplayName("Recover password with a used token | ValidationException")
    void recoverPasswordUsedToken() {
        users.registerCustomer("Ali Rezai", "ali@x.com", "", PASSWORD);
        passwordReset.requestPasswordReset("ali@x.com");
        String token = tokenFromLastMessage();
        passwordReset.resetPassword(token, "NewPass123");
        assertThrows(ValidationException.class, () -> passwordReset.resetPassword(token, "Another123"));
    }

    // ---------- profile and address ----------

    @Test
    @DisplayName("Edit profile with a duplicate email | DuplicateException")
    void editProfileDuplicateEmail() {
        loginNewCustomer("ali@x.com");
        String second = loginNewCustomer("sara@x.com");
        assertThrows(DuplicateException.class, () -> users.updateProfile(second, "Sara N", "ali@x.com", ""));
    }

    @Test
    @DisplayName("Choose an address of another customer at checkout | NotFoundException")
    void checkoutWithForeignAddress() {
        String first = loginNewCustomer("ali@x.com");
        String foreignAddressId = addresses.addAddress(first, sampleAddress(), true).getId();
        String second = loginNewCustomer("sara@x.com");
        carts.addProduct(second, laptop.getId(), 1);
        assertThrows(NotFoundException.class, () -> orders.checkout(second, foreignAddressId));
    }

    // ---------- cart ----------

    @Test
    @DisplayName("Add the same product again increases the quantity of the same item | success")
    void addSameProductTwice() {
        String session = loginNewCustomer("ali@x.com");
        carts.addProduct(session, laptop.getId(), 1);
        carts.addProduct(session, laptop.getId(), 2);
        assertEquals(1, carts.getCart(session).getItems().size());
        assertEquals(3, carts.getCart(session).getItems().get(0).getQuantity().value());
    }

    @Test
    @DisplayName("Add more than the stock to the cart | InsufficientStockException")
    void addMoreThanStock() {
        String session = loginNewCustomer("ali@x.com");
        assertThrows(InsufficientStockException.class, () -> carts.addProduct(session, laptop.getId(), 6));
    }

    @Test
    @DisplayName("Change the quantity to less than 1 | InvalidQuantityException")
    void changeQuantityBelowOne() {
        String session = loginNewCustomer("ali@x.com");
        carts.addProduct(session, laptop.getId(), 1);
        assertThrows(InvalidQuantityException.class, () -> carts.changeQuantity(session, laptop.getId(), 0));
    }

    @Test
    @DisplayName("Change the quantity to more than the stock | InsufficientStockException")
    void changeQuantityAboveStock() {
        String session = loginNewCustomer("ali@x.com");
        carts.addProduct(session, laptop.getId(), 1);
        assertThrows(InsufficientStockException.class, () -> carts.changeQuantity(session, laptop.getId(), 6));
    }

    // ---------- checkout ----------

    @Test
    @DisplayName("Checkout with an empty cart | EmptyCartException")
    void checkoutEmptyCart() {
        String session = loginNewCustomer("ali@x.com");
        String addressId = addresses.addAddress(session, sampleAddress(), true).getId();
        assertThrows(EmptyCartException.class, () -> orders.checkout(session, addressId));
    }

    @Test
    @DisplayName("Checkout with an unavailable product; the cart stays unchanged | UnavailableProductException")
    void checkoutUnavailableProduct() {
        String session = loginNewCustomer("ali@x.com");
        String addressId = addresses.addAddress(session, sampleAddress(), true).getId();
        carts.addProduct(session, laptop.getId(), 2);
        inventory.changeStock(adminSession, laptop.getId(), -5);
        assertThrows(UnavailableProductException.class, () -> orders.checkout(session, addressId));
        assertEquals(1, carts.getCart(session).getItems().size());
    }

    @Test
    @DisplayName("Checkout creates an unpaid order and the cart becomes empty | success")
    void checkoutCreatesOrder() {
        String session = loginNewCustomer("ali@x.com");
        Order order = placeOrder(session, laptop, 2);
        assertEquals(OrderStatus.UNPAID, order.getStatus());
        assertEquals(Money.of(2000), order.getTotalAmount());
        assertTrue(carts.getCart(session).isEmpty());
    }

    // ---------- payment ----------

    @Test
    @DisplayName("Paid amount differs from the order amount; the order stays unpaid | PaymentMismatchException")
    void paymentMismatch() {
        String session = loginNewCustomer("ali@x.com");
        Order order = placeOrder(session, laptop, 1);
        gateway.setScenario(SimulatedPaymentGateway.Scenario.WRONG_AMOUNT);
        assertThrows(PaymentMismatchException.class, () -> payments.pay(session, order.getId(), gateway));
        assertEquals(OrderStatus.UNPAID, orders.getOrderOf(session, order.getId()).getStatus());
    }

    @Test
    @DisplayName("A failed payment is recorded and the order stays unpaid | success")
    void failedPayment() {
        String session = loginNewCustomer("ali@x.com");
        Order order = placeOrder(session, laptop, 1);
        gateway.setScenario(SimulatedPaymentGateway.Scenario.FAILURE);
        Payment payment = payments.pay(session, order.getId(), gateway);
        assertFalse(payment.isSuccessful());
        assertEquals(1, payments.getPaymentsOf(session, order.getId()).size());
        assertEquals(OrderStatus.UNPAID, orders.getOrderOf(session, order.getId()).getStatus());
    }

    @Test
    @DisplayName("A successful payment makes the order paid | success")
    void successfulPayment() {
        String session = loginNewCustomer("ali@x.com");
        Order order = placeOrder(session, laptop, 1);
        Payment payment = payments.pay(session, order.getId(), gateway);
        assertTrue(payment.isSuccessful());
        assertEquals(OrderStatus.PAID, orders.getOrderOf(session, order.getId()).getStatus());
    }

    @Test
    @DisplayName("Pay an already paid order again | AlreadyPaidException")
    void payTwice() {
        String session = loginNewCustomer("ali@x.com");
        Order order = placeAndPay(session, laptop, 1);
        assertThrows(AlreadyPaidException.class, () -> payments.pay(session, order.getId(), gateway));
    }

    @Test
    @DisplayName("A successful payment reduces the stock and is written in the stock log | success")
    void paymentReducesStock() {
        String session = loginNewCustomer("ali@x.com");
        placeAndPay(session, laptop, 2);
        assertEquals(3, products.getProduct(laptop.getId()).getStock());
        assertTrue(inventory.getLog(adminSession).stream()
                .anyMatch(e -> e.getReason() == StockChangeReason.SALE && e.getChange() == -2));
    }

    @Test
    @DisplayName("Stock runs out between checkout and payment; payment is rejected before the gateway | InsufficientStockException")
    void stockRunsOutBeforePayment() {
        String session = loginNewCustomer("ali@x.com");
        Order order = placeOrder(session, laptop, 2);
        inventory.changeStock(adminSession, laptop.getId(), -5);
        assertThrows(InsufficientStockException.class, () -> payments.pay(session, order.getId(), gateway));
        assertEquals(OrderStatus.UNPAID, orders.getOrderOf(session, order.getId()).getStatus());
    }

    // ---------- reviews ----------

    @Test
    @DisplayName("Review a product that was not bought | PurchaseRequiredException")
    void reviewWithoutPurchase() {
        String session = loginNewCustomer("ali@x.com");
        assertThrows(PurchaseRequiredException.class, () -> reviews.addReview(session, laptop.getId(), 5, "Great"));
    }

    @Test
    @DisplayName("Review with an empty text | ValidationException")
    void reviewWithEmptyText() {
        String session = loginNewCustomer("ali@x.com");
        placeAndPay(session, laptop, 1);
        assertThrows(ValidationException.class, () -> reviews.addReview(session, laptop.getId(), 5, "  "));
    }

    @Test
    @DisplayName("Add a review and the average rating is updated | success")
    void reviewUpdatesAverage() {
        String session = loginNewCustomer("ali@x.com");
        placeAndPay(session, laptop, 1);
        reviews.addReview(session, laptop.getId(), 4, "Great laptop");
        assertEquals(4.0, products.getProduct(laptop.getId()).averageRating());
    }

    @Test
    @DisplayName("Public reviews hide the personal information of the author | success")
    void publicReviewHidesAuthor() {
        String session = loginNewCustomer("ali@x.com");
        placeAndPay(session, laptop, 1);
        reviews.addReview(session, laptop.getId(), 5, "Excellent");
        List<PublicReview> list = reviews.getPublicReviews(laptop.getId());
        assertEquals(1, list.size());
        assertFalse(list.get(0).authorAlias().contains("Rezai"));
        assertFalse(list.get(0).authorAlias().contains("@"));
    }

    // ---------- orders ----------

    @Test
    @DisplayName("See the order of another customer | AccessDeniedException")
    void seeForeignOrder() {
        String first = loginNewCustomer("ali@x.com");
        Order order = placeOrder(first, laptop, 1);
        String second = loginNewCustomer("sara@x.com");
        assertThrows(AccessDeniedException.class, () -> orders.getOrderOf(second, order.getId()));
    }

    @Test
    @DisplayName("Admin view of payments has no gateway reference | success")
    void adminPaymentViewHasNoReference() {
        String session = loginNewCustomer("ali@x.com");
        Order order = placeAndPay(session, laptop, 1);
        String reference = payments.getPaymentsOf(session, order.getId()).get(0).getGatewayReference();
        List<AdminPaymentView> views = payments.getPaymentsForAdmin(adminSession, order.getId());
        assertEquals(1, views.size());
        assertFalse(views.get(0).toString().contains(reference));
    }

    @Test
    @DisplayName("Admin filters orders by status | success")
    void adminFiltersOrders() {
        String first = loginNewCustomer("ali@x.com");
        placeAndPay(first, laptop, 1);
        String second = loginNewCustomer("sara@x.com");
        placeOrder(second, phone, 1);
        assertEquals(2, orders.getAllOrders(adminSession, Optional.empty()).size());
        assertEquals(1, orders.getAllOrders(adminSession, Optional.of(OrderStatus.PAID)).size());
        assertEquals(1, orders.getAllOrders(adminSession, Optional.of(OrderStatus.UNPAID)).size());
    }

    @Test
    @DisplayName("Customer asks for all orders | AccessDeniedException")
    void customerAsksAllOrders() {
        String session = loginNewCustomer("ali@x.com");
        assertThrows(AccessDeniedException.class, () -> orders.getAllOrders(session, Optional.empty()));
    }

    // ---------- inventory ----------

    @Test
    @DisplayName("Decrease the stock below zero; the stock stays unchanged | NegativeStockException")
    void stockBelowZero() {
        assertThrows(NegativeStockException.class, () -> inventory.changeStock(adminSession, laptop.getId(), -6));
        assertEquals(5, products.getProduct(laptop.getId()).getStock());
    }

    @Test
    @DisplayName("Stock change by the admin is written in the log | success")
    void adminStockChangeIsLogged() {
        inventory.changeStock(adminSession, laptop.getId(), 4);
        assertEquals(9, products.getProduct(laptop.getId()).getStock());
        var log = inventory.getLog(adminSession);
        assertEquals(1, log.size());
        assertEquals(StockChangeReason.ADMIN_CHANGE, log.get(0).getReason());
        assertEquals(5, log.get(0).getStockBefore());
        assertEquals(9, log.get(0).getStockAfter());
    }

    // ---------- catalog ----------

    @Test
    @DisplayName("Search returns only the active matching products | success")
    void searchOnlyActive() {
        String categoryId = laptop.getCategoryId();
        Product old = products.createProduct(adminSession, details("Laptop Old", 300, 2, categoryId));
        products.deactivateProduct(adminSession, old.getId());
        List<Product> found = products.search("laptop");
        assertEquals(1, found.size());
        assertEquals(laptop.getId(), found.get(0).getId());
    }

    @Test
    @DisplayName("Sort by cheapest | success")
    void sortByCheapest() {
        List<Product> sorted = products.filterAndSort(ProductFilter.none(), ProductSortOption.CHEAPEST);
        assertEquals(phone.getId(), sorted.get(0).getId());
        assertEquals(laptop.getId(), sorted.get(1).getId());
    }

    @Test
    @DisplayName("A deactivated product is hidden from lists and the old order stays | success")
    void deactivatedProductHidden() {
        String session = loginNewCustomer("ali@x.com");
        Order order = placeAndPay(session, laptop, 1);
        products.deactivateProduct(adminSession, laptop.getId());
        assertFalse(products.getActiveProducts().stream().anyMatch(p -> p.getId().equals(laptop.getId())));
        assertEquals(1, orders.getOrderOf(session, order.getId()).getItems().size());
    }

    @Test
    @DisplayName("Search with more than 100 characters | ValidationException")
    void searchTooLong() {
        String longPhrase = "a".repeat(101);
        assertThrows(ValidationException.class, () -> products.search(longPhrase));
    }
}