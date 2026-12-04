package org.example.cli;

import java.util.List;
import java.util.Optional;
import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.enums.ProductSortOption;
import org.example.model.vo.Money;
import org.example.model.vo.ProductFilter;
import org.example.model.vo.PublicReview;
import org.example.model.vo.Rating;

/** Browse, search, filter, categories and product details. */
public class CatalogCli {

    private final ConsoleIO io;
    private final ServiceBundle services;
    private final SessionContext context;
    private final ProductTexts texts;

    public CatalogCli(ConsoleIO io, ServiceBundle services, SessionContext context) {
        this.io = io;
        this.services = services;
        this.context = context;
        this.texts = new ProductTexts(services.products());
    }

    public void browseProducts() {
        showProducts(services.products().getActiveProducts(), "There are no products yet.");
    }

    public void searchProducts() {
        String phrase = io.prompt("Search phrase");
        showProducts(services.products().search(phrase), "No product matches your search.");
    }

    public void filterAndSort() {
        ProductFilter filter = readFilter();
        Optional<ProductSortOption> sort = io.choose("Sort by:", List.of(ProductSortOption.values()),
                ProductSortOption::name);
        showProducts(services.products().filterAndSort(filter, sort.orElse(ProductSortOption.NEWEST)),
                "No product matches your filter.");
    }

    public void browseCategories() {
        Optional<Category> category = io.choose("Categories:", services.products().getActiveCategories(),
                Category::getName);
        if (category.isPresent()) {
            showProducts(services.products().getActiveProductsByCategory(category.get().getId()),
                    "There is no product in this category.");
        }
    }

    private ProductFilter readFilter() {
        Optional<String> categoryId = io.choose("Category (0 for any):", services.products().getActiveCategories(),
                Category::getName).map(Category::getId);
        Optional<Money> minPrice = optionalText(io.prompt("Minimum price (empty for any)")).map(Money::parse);
        Optional<Money> maxPrice = optionalText(io.prompt("Maximum price (empty for any)")).map(Money::parse);
        Optional<String> brand = optionalText(io.prompt("Brand (empty for any)"));
        Optional<Rating> minRating = optionalText(io.prompt("Minimum rating 1-5 (empty for any)"))
                .map(text -> Rating.of(io.parseWholeNumber(text)));
        boolean availableOnly = io.confirm("Only available products?");
        return new ProductFilter(categoryId, minPrice, maxPrice, brand, minRating, availableOnly);
    }

    private void showProducts(List<Product> products, String emptyMessage) {
        if (products.isEmpty()) {
            io.println(emptyMessage);
            return;
        }
        io.choose("Products (choose one to see its details):", products, texts::line)
                .ifPresent(this::showDetails);
    }

    private void showDetails(Product product) {
        io.println(texts.details(product));
        List<PublicReview> reviews = services.reviews().getPublicReviews(product.getId());
        if (reviews.isEmpty()) {
            io.println("Reviews: none yet");
        } else {
            io.println("Reviews:");
            reviews.forEach(r -> io.println("  - " + CliFormatter.reviewLine(r)));
        }
        offerToAddToCart(product);
    }

    private void offerToAddToCart(Product product) {
        if (!context.isCustomer()) {
            io.println("Log in as a customer to add this product to your cart.");
            return;
        }
        if (io.confirm("Add this product to your cart?")) {
            int quantity = io.promptInt("Quantity");
            services.carts().addProduct(context.sessionId(), product.getId(), quantity);
            io.println("The product was added to your cart.");
        }
    }

    private Optional<String> optionalText(String text) {
        return text.isBlank() ? Optional.empty() : Optional.of(text.trim());
    }
}
