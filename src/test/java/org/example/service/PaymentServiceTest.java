package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.enums.ProductSortOption;
import org.example.model.exception.InsufficientStockException;
import org.example.model.exception.NegativeStockException;
import org.example.model.exception.PaymentMismatchException;
import org.example.model.vo.AddressDetails;
import org.example.model.vo.Money;
import org.example.model.vo.PaymentGatewayResult;
import org.example.model.vo.ProductDetails;
import org.example.model.vo.ProductFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Checks what a payment changes in the stock, the sales count and the purchase history. */
class PaymentServiceTest {

    private ProductService products;
    private CartService carts;
    private OrderService orders;
    private InventoryService inventory;
    private PaymentService payments;
    private SimulatedPaymentGateway gateway;

    private String adminSession;
    private String customerId;
    private String customerSession;
    private String addressId;
    private Product laptop;
    private Product phone;

    @BeforeEach
    void setUp() {
        SessionService sessions = new SessionService();
        UserRepository userRepository = new InMemoryUserRepository();
        AccessGuard access = new AccessService(sessions, userRepository);
        UserService users = new UserService(userRepository, access);
        products = new ProductService(access);
        carts = new CartService(access, products);
        orders = new OrderService(access, carts);
        inventory = new InventoryService(access, products, products);
        payments = new PaymentService(orders, inventory);
        gateway = new SimulatedPaymentGateway();

        User admin = users.registerAdmin("Shop Admin", "admin@shop.com", "", "Admin12345");
        adminSession = sessions.open(admin.getId()).getId();
        String categoryId = products.createCategory(adminSession, "Digital").getId();        laptop = products.createProduct(adminSession, details("Laptop", categoryId));
        phone = products.createProduct(adminSession, details("Phone", categoryId));

        User customer = users.registerCustomer("Ali Rezai", "ali@x.com", "", "Passw0rdX");
        customerId = customer.getId();
        customerSession = sessions.open(customerId).getId();
        AddressDetails address = AddressDetails.of("Home", "Ali Rezai", "09121234567", "Iran", "Tehran",
                "Valiasr St 1", "1234567890");
        addressId = new AddressService(access).addAddress(customerSession, address, true).getId();
    }

    private ProductDetails details(String name, String categoryId) {
        return new ProductDetails(name, "A " + name, "Acme", Money.of(1000), 5, categoryId, List.of());
    }

    private Order placeOrder(Product product, int quantity) {
        carts.addProduct(customerSession, product.getId(), quantity);
        return orders.checkout(customerSession, addressId);
    }

    private void assertNothingSold(Product product) {
        assertEquals(5, product.getStock());
        assertEquals(0, product.getSalesCount());
        assertTrue(inventory.getLog(adminSession).isEmpty());
    }

    @Test
    void successfulPaymentReducesStockAndCountsTheSale() {
        Order order = placeOrder(laptop, 2);

        payments.pay(customerSession, order.getId(), gateway);

        assertEquals(3, laptop.getStock());
        assertEquals(2, laptop.getSalesCount());
    }

    @Test
    void failedPaymentChangesNeitherStockNorSales() {
        Order order = placeOrder(laptop, 2);
        gateway.setScenario(SimulatedPaymentGateway.Scenario.FAILURE);

        payments.pay(customerSession, order.getId(), gateway);

        assertNothingSold(laptop);
    }

    @Test
    void wrongAmountChangesNeitherStockNorSales() {
        Order order = placeOrder(laptop, 2);
        gateway.setScenario(SimulatedPaymentGateway.Scenario.WRONG_AMOUNT);

        assertThrows(PaymentMismatchException.class,
                () -> payments.pay(customerSession, order.getId(), gateway));

        assertNothingSold(laptop);
    }

    @Test
    void gatewayIsNotCalledWhenStockIsNotEnough() {
        Order order = placeOrder(laptop, 2);
        inventory.changeStock(adminSession, laptop.getId(), -4);
        CountingGateway countingGateway = new CountingGateway();

        assertThrows(InsufficientStockException.class,
                () -> payments.pay(customerSession, order.getId(), countingGateway));

        assertEquals(0, countingGateway.calls);
        assertEquals(1, laptop.getStock());
        assertEquals(0, laptop.getSalesCount());
    }

    @Test
    void recordSaleChangesNothingWhenOneProductHasNotEnoughStock() {
        carts.addProduct(customerSession, laptop.getId(), 2);
        Order order = placeOrder(phone, 2);
        inventory.changeStock(adminSession, phone.getId(), -4);

        assertThrows(NegativeStockException.class,
                () -> inventory.recordSale(order.getId(), order.getItems()));

        assertEquals(5, laptop.getStock());
        assertEquals(1, phone.getStock());
        assertEquals(0, laptop.getSalesCount());
        assertEquals(0, phone.getSalesCount());
        // Only the admin change above is in the log; the rejected sale added nothing.
        assertEquals(1, inventory.getLog(adminSession).size());
    }

    @Test
    void mostPopularShowsTheSoldProductFirst() {
        Order order = placeOrder(phone, 1);

        payments.pay(customerSession, order.getId(), gateway);

        List<Product> sorted = products.filterAndSort(ProductFilter.none(), ProductSortOption.MOST_POPULAR);
        assertEquals(phone.getId(), sorted.get(0).getId());
    }

    @Test
    void productIsPurchasedOnlyAfterPayment() {
        PurchaseHistory history = orders;
        Order order = placeOrder(laptop, 1);
        assertFalse(history.hasPurchased(customerId, laptop.getId()));

        payments.pay(customerSession, order.getId(), gateway);

        assertTrue(history.hasPurchased(customerId, laptop.getId()));
    }

    /** A gateway that only counts how many times it was asked to charge. */
    private static class CountingGateway implements PaymentGateway {

        private int calls;

        @Override
        public PaymentGatewayResult charge(Order order) {
            calls++;
            return new PaymentGatewayResult(true, order.getTotalAmount(), "TRX-TEST");
        }
    }
}