package org.example;

import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.vo.Money;
import org.example.model.vo.ProductDetails;
import org.example.service.ProductAdministration;
import org.example.service.SessionService;
import org.example.service.UserService;

/** Sample data (accounts, categories and products) for trying the program. */
final class SampleData {

    static final String ADMIN_ID_HINT = "admin@shop.com";
    static final String CUSTOMER_ID_HINT = "customer@shop.com";
    private static final String IMAGE_BASE_URL = "https://images.example.com/";

    private SampleData() {
    }

    static void load(UserService users, SessionService sessions, ProductAdministration products) {
        var admin = users.registerAdmin("Shop Admin", ADMIN_ID_HINT, "", "Admin12345");
        users.registerCustomer("Sample Customer", CUSTOMER_ID_HINT, "", "Customer123");

        String adminSession = sessions.open(admin.getId()).getId();
        Category digital = products.createCategory(adminSession, "Digital");
        Category home = products.createCategory(adminSession, "Home");
        Category books = products.createCategory(adminSession, "Books");

        add(products, adminSession, "Laptop Pro 15", "15 inch laptop, 16GB RAM", "Acme", 45_000_000, 5, digital);
        add(products, adminSession, "Smartphone X", "6.5 inch smartphone", "Nova", 20_000_000, 10, digital);
        add(products, adminSession, "Wireless Headphones", "Noise cancelling headphones", "Nova", 3_500_000, 20, digital);
        add(products, adminSession, "Coffee Maker", "Automatic drip coffee maker", "BrewCo", 2_800_000, 7, home);
        add(products, adminSession, "Desk Lamp", "LED desk lamp", "Lumi", 650_000, 15, home);
        add(products, adminSession, "Clean Code", "A handbook of agile software craftsmanship", "Pearson", 900_000, 12, books);
        sessions.end(adminSession);
    }

    private static Product add(ProductAdministration products, String adminSession, String name, String description,
                               String brand, long price, int stock, Category category) {
        String image = IMAGE_BASE_URL + name.toLowerCase().replace(' ', '-') + ".jpg";
        return products.createProduct(adminSession, new ProductDetails(name, description, brand,
                Money.of(price), stock, category.getId(), java.util.List.of(image)));
    }
}