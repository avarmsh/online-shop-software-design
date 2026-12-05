package org.example.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.enums.ProductSortOption;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.vo.OrderItem;
import org.example.model.vo.ProductDetails;
import org.example.model.vo.ProductFilter;

/** The catalog: products, categories, search, filter, sort and product management by the admin. */
public class ProductService implements ProductCatalog, ProductAdministration {

    private static final int MAX_SEARCH_LENGTH = 100;

    private final UserService userService;
    private final Map<String, Product> products = new LinkedHashMap<>();
    private final Map<String, Category> categories = new LinkedHashMap<>();
    private final IdGenerator productIds = new IdGenerator("P");
    private final IdGenerator categoryIds = new IdGenerator("C");

    public ProductService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public List<Product> getActiveProducts() {
        return products.values().stream().filter(this::isListed).toList();
    }

    @Override
    public Product getActiveProduct(String productId) {
        Product product = products.get(productId);
        if (product == null || !isListed(product)) {
            throw new NotFoundException("Product", productId);
        }
        return product;
    }

    @Override
    public List<Product> search(String phrase) {
        if (phrase == null || phrase.isBlank()) {
            throw new ValidationException("Search phrase must not be empty");
        }
        if (phrase.length() > MAX_SEARCH_LENGTH) {
            throw new ValidationException("Search phrase must have at most " + MAX_SEARCH_LENGTH + " characters");
        }
        return getActiveProducts().stream().filter(p -> p.matchesPhrase(phrase)).toList();
    }

    @Override
    public List<Product> filterAndSort(ProductFilter filter, ProductSortOption sortOption) {
        ProductSortOption option = sortOption == null ? ProductSortOption.NEWEST : sortOption;
        return getActiveProducts().stream()
                .filter(filter::matches)
                .sorted(option.comparator())
                .toList();
    }

    @Override
    public List<Category> getActiveCategories() {
        return categories.values().stream().filter(Category::isActive).toList();
    }

    @Override
    public List<Product> getActiveProductsByCategory(String categoryId) {
        Category category = getCategory(categoryId);
        if (!category.isActive()) {
            throw new NotFoundException("Category", categoryId);
        }
        return getActiveProducts().stream().filter(p -> p.getCategoryId().equals(categoryId)).toList();
    }

    @Override
    public Category createCategory(String name) {
        Category category = new Category(categoryIds.next(), name);
        categories.put(category.getId(), category);
        return category;
    }

    @Override
    public Product createProduct(String sessionId, ProductDetails details) {
        userService.requireAdmin(sessionId);
        getCategory(details.categoryId());
        Product product = new Product(productIds.next(), details, LocalDateTime.now());
        products.put(product.getId(), product);
        return product;
    }

    @Override
    public Product updateProduct(String sessionId, String productId, ProductDetails details) {
        userService.requireAdmin(sessionId);
        getCategory(details.categoryId());
        Product product = getProduct(productId);
        product.update(details);
        return product;
    }

    @Override
    public void deactivateProduct(String sessionId, String productId) {
        userService.requireAdmin(sessionId);
        getProduct(productId).deactivate();
    }

    @Override
    public List<Product> getAllProducts(String sessionId) {
        userService.requireAdmin(sessionId);
        return List.copyOf(products.values());
    }

    @Override
    public Product getProduct(String productId) {
        Product product = products.get(productId);
        if (product == null) {
            throw new NotFoundException("Product", productId);
        }
        return product;
    }

    @Override
    public Category getCategory(String categoryId) {
        Category category = categories.get(categoryId);
        if (category == null) {
            throw new NotFoundException("Category", String.valueOf(categoryId));
        }
        return category;
    }

    public void recordSales(List<OrderItem> items) {
        items.forEach(item -> getProduct(item.productId()).recordSale(item.quantity()));
    }

    /** A product is listed when it and its category are active. */
    private boolean isListed(Product product) {
        Category category = categories.get(product.getCategoryId());
        return product.isActive() && (category == null || category.isActive());
    }
}