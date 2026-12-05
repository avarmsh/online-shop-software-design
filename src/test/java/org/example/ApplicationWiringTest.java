package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.example.cli.ServiceBundle;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.entity.Product;
import org.example.model.enums.OrderStatus;
import org.example.model.enums.StockChangeReason;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.PurchaseRequiredException;
import org.example.model.vo.AddressDetails;
import org.example.model.vo.PublicReview;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Integration checks of the real wiring: every test builds its services with AppFactory, the same
 * composition root that Main uses. The unit tests of each service stay in their own test classes.
 */
class ApplicationWiringTest {

    private static final String ADMIN_EMAIL = "admin@shop.com";
    private static final String ADMIN_PASSWORD = "Admin12345";
    private static final String CUSTOMER_EMAIL = "customer@shop.com";
    private static final String CUSTOMER_PASSWORD = "Customer123";

    private static AddressDetails sampleAddress() {
        return AddressDetails.of("Home", "Sample Customer", "09121234567", "Iran", "Tehran",
                "Valiasr St 1", "1234567890");
    }

    private static Product laptop(ServiceBundle services) {
        return services.catalog().getActiveProducts().stream()
                .filter(p -> p.getName().equals("Laptop Pro 15"))
                .findFirst()
                .orElseThrow();
    }

    /** Logs in the sample customer, saves an address and puts two laptops into an order. */
    private static Order placeLaptopOrder(ServiceBundle services, String customerSession) {
        String addressId = services.addresses().addAddress(customerSession, sampleAddress(), true).getId();
        services.carts().addProduct(customerSession, laptop(services).getId(), 2);
        return services.orders().checkout(customerSession, addressId);
    }

    @Test
    @DisplayName("Register, login, profile, logout | all services share one user store and one session store")
    void usersAndSessionsAreSharedByAllServices() {
        ServiceBundle services = AppFactory.createServices(false);
        services.users().registerCustomer("Ali Rezai", "ali@x.com", "", "Passw0rdX");

        String session = services.auth().login("ali@x.com", "Passw0rdX").getId();

        assertEquals("Ali Rezai", services.users().getProfile(session).fullName());
        assertEquals("Ali Rezai", services.access().requireLoggedIn(session).getFullName());
        assertTrue(services.carts().getCart(session).getItems().isEmpty());

        services.auth().logout(session);

        assertThrows(AuthenticationException.class, () -> services.users().getProfile(session));
        assertThrows(AuthenticationException.class, () -> services.carts().getCart(session));
        assertThrows(AuthenticationException.class, () -> services.addresses().listAddresses(session));
    }

    @Test
    @DisplayName("Password recovery end to end | new password works, old password is rejected")
    void passwordRecoveryWorksThroughTheFactoryGraph() {
        ServiceBundle services = AppFactory.createServices(false);
        services.users().registerCustomer("Ali Rezai", "ali@x.com", "", "OldPass123");

        services.passwordReset().requestPasswordReset("ali@x.com");
        List<String> messages = services.messageLog().sentMessages();
        String message = messages.get(messages.size() - 1);
        String token = message.substring(message.indexOf("token=") + "token=".length()).trim();
        services.passwordReset().resetPassword(token, "NewPass123");

        assertThrows(AuthenticationException.class, () -> services.auth().login("ali@x.com", "OldPass123"));
        assertFalse(services.auth().login("ali@x.com", "NewPass123").getId().isEmpty());
    }

    @Test
    @DisplayName("Sample data | both sample accounts log in, roles are enforced, catalog is filled")
    void sampleDataAccountsWork() {
        ServiceBundle services = AppFactory.createServices(true);

        String adminSession = services.auth().login(ADMIN_EMAIL, ADMIN_PASSWORD).getId();
        String customerSession = services.auth().login(CUSTOMER_EMAIL, CUSTOMER_PASSWORD).getId();

        assertEquals("Shop Admin", services.access().requireAdmin(adminSession).getFullName());
        assertThrows(AccessDeniedException.class, () -> services.access().requireAdmin(customerSession));
        assertThrows(AccessDeniedException.class, () -> services.access().requireCustomer(adminSession));
        assertEquals(6, services.catalog().getActiveProducts().size());
        assertEquals(3, services.catalog().getActiveCategories().size());
    }

    @Test
    @DisplayName("Factory without sample data | empty shop, sample accounts do not exist")
    void factoryWithoutSampleDataStartsEmpty() {
        ServiceBundle services = AppFactory.createServices(false);

        assertTrue(services.catalog().getActiveProducts().isEmpty());
        assertThrows(AuthenticationException.class, () -> services.auth().login(ADMIN_EMAIL, ADMIN_PASSWORD));
    }

    @Test
    @DisplayName("Two factory calls | two independent object graphs")
    void everyFactoryCallBuildsItsOwnGraph() {
        ServiceBundle first = AppFactory.createServices(false);
        ServiceBundle second = AppFactory.createServices(false);
        first.users().registerCustomer("Ali Rezai", "ali@x.com", "", "Passw0rdX");

        assertFalse(first.auth().login("ali@x.com", "Passw0rdX").getId().isEmpty());
        assertThrows(AuthenticationException.class, () -> second.auth().login("ali@x.com", "Passw0rdX"));
    }

    @Test
    @DisplayName("Purchase end to end | order paid, stock and log updated, review allowed")
    void fullPurchaseFlow() {
        ServiceBundle services = AppFactory.createServices(true);
        String adminSession = services.auth().login(ADMIN_EMAIL, ADMIN_PASSWORD).getId();
        String customerSession = services.auth().login(CUSTOMER_EMAIL, CUSTOMER_PASSWORD).getId();
        Product laptop = laptop(services);
        int stockBefore = laptop.getStock();
        Order order = placeLaptopOrder(services, customerSession);

        assertTrue(services.carts().getCart(customerSession).getItems().isEmpty());
        assertEquals(OrderStatus.UNPAID, order.getStatus());

        Payment payment = services.payments().pay(customerSession, order.getId(), services.gateway());

        assertTrue(payment.isSuccessful());
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(stockBefore - 2, services.catalog().getProduct(laptop.getId()).getStock());
        assertEquals(2, services.catalog().getProduct(laptop.getId()).getSalesCount());
        assertEquals(1, services.inventory().getLog(adminSession).size());
        assertEquals(StockChangeReason.SALE, services.inventory().getLog(adminSession).get(0).getReason());
        assertEquals(1, services.payments().getPaymentsForAdmin(adminSession, order.getId()).size());

        services.reviews().addReview(customerSession, laptop.getId(), 5, "Great laptop");
        List<PublicReview> reviews = services.reviews().getPublicReviews(laptop.getId());

        assertEquals(1, reviews.size());
        assertEquals(5, reviews.get(0).rating());
    }

    @Test
    @DisplayName("Gateway FAILURE chosen through the bundle | order stays unpaid, stock unchanged, no review")
    void failedPaymentKeepsEverythingUnchanged() {
        ServiceBundle services = AppFactory.createServices(true);
        String customerSession = services.auth().login(CUSTOMER_EMAIL, CUSTOMER_PASSWORD).getId();
        Product laptop = laptop(services);
        int stockBefore = laptop.getStock();
        Order order = placeLaptopOrder(services, customerSession);

        assertTrue(services.simulation().isPresent());
        assertSame(services.gateway(), services.simulation().get());
        services.simulation().get().selectScenario("FAILURE");
        Payment payment = services.payments().pay(customerSession, order.getId(), services.gateway());

        assertFalse(payment.isSuccessful());
        assertEquals(OrderStatus.UNPAID, order.getStatus());
        assertEquals(stockBefore, services.catalog().getProduct(laptop.getId()).getStock());
        assertThrows(PurchaseRequiredException.class,
                () -> services.reviews().addReview(customerSession, laptop.getId(), 5, "Great laptop"));
    }
}