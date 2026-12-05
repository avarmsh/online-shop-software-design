package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.NotFoundException;
import org.example.model.vo.Money;
import org.example.model.vo.ProductDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Checks ProductService through its three interfaces. */
class ProductServiceTest {

    private SessionService sessions;
    private UserService users;
    private ProductLookup lookup;
    private ProductCatalog catalog;
    private ProductAdministration administration;

    private String adminSession;
    private String categoryId;
    private Product laptop;

    @BeforeEach
    void setUp() {
        sessions = new SessionService();
        UserRepository userRepository = new InMemoryUserRepository();
        AccessGuard access = new AccessService(sessions, userRepository);
        users = new UserService(userRepository, access);
        ProductService products = new ProductService(access);
        lookup = products;
        catalog = products;
        administration = products;

        User admin = users.registerAdmin("Shop Admin", "admin@shop.com", "", "Admin12345");
        adminSession = sessions.open(admin.getId()).getId();
        categoryId = administration.createCategory(adminSession, "Digital").getId();
        laptop = administration.createProduct(adminSession, details("Laptop"));
    }

    private ProductDetails details(String name) {
        return new ProductDetails(name, "A " + name, "Acme", Money.of(1000), 5, categoryId, List.of());
    }

    @Test
    void deactivatedProductIsHiddenButCanStillBeFound() {
        administration.deactivateProduct(adminSession, laptop.getId());

        assertTrue(catalog.getActiveProducts().isEmpty());
        assertThrows(NotFoundException.class, () -> lookup.getActiveProduct(laptop.getId()));
        assertEquals(laptop.getId(), lookup.getProduct(laptop.getId()).getId());
    }

    @Test
    void catalogShowsTheChangeMadeByTheAdmin() {
        administration.updateProduct(adminSession, laptop.getId(), details("Notebook"));

        assertEquals("Notebook", catalog.getActiveProducts().get(0).getName());
    }

    @Test
    void customerCannotCreateProduct() {
        User customer = users.registerCustomer("Ali Rezai", "ali@x.com", "", "Passw0rdX");
        String customerSession = sessions.open(customer.getId()).getId();

        assertThrows(AccessDeniedException.class,
                () -> administration.createProduct(customerSession, details("Phone")));
    }

    @Test
    void customerCannotCreateCategory() {
        User customer = users.registerCustomer("Ali Rezai", "ali@x.com", "", "Passw0rdX");
        String customerSession = sessions.open(customer.getId()).getId();

        assertThrows(AccessDeniedException.class, () -> administration.createCategory(customerSession, "Toys"));
        assertEquals(1, catalog.getActiveCategories().size());
    }

    @Test
    void loggedOutUserCannotCreateCategory() {
        sessions.end(adminSession);

        assertThrows(AuthenticationException.class, () -> administration.createCategory(adminSession, "Toys"));
        assertThrows(AuthenticationException.class, () -> administration.createCategory(null, "Toys"));
        assertEquals(1, catalog.getActiveCategories().size());
    }

    @Test
    void adminCanCreateCategory() {
        String newId = administration.createCategory(adminSession, "Toys").getId();

        assertEquals("Toys", catalog.getCategory(newId).getName());
        assertEquals(2, catalog.getActiveCategories().size());
    }
}