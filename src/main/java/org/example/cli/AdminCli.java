package org.example.cli;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.example.model.entity.Category;
import org.example.model.entity.InventoryLogEntry;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.enums.OrderStatus;
import org.example.model.vo.Money;
import org.example.model.vo.ProductDetails;

/** Admin page: stock, products and orders. */
public class AdminCli {

    private final ConsoleIO io;
    private final ServiceBundle services;
    private final SessionContext context;
    private final ProductTexts texts;

    public AdminCli(ConsoleIO io, ServiceBundle services, SessionContext context) {
        this.io = io;
        this.services = services;
        this.context = context;
        this.texts = new ProductTexts(services.catalog());
    }

    /** The service checks the role, so a customer gets AccessDeniedException here. */
    public void openAdminPage() {
        services.access().requireAdmin(context.sessionId());
        new Menu("Admin page", "Back")
                .add("Show stock", this::showStock)
                .add("Change stock", this::changeStock)
                .add("Show stock change log", this::showLog)
                .add("Create product", this::createProduct)
                .add("Edit product", this::editProduct)
                .add("Deactivate product", this::deactivateProduct)
                .add("Manage orders", this::manageOrders)
                .runLoop(io);
    }

    private void showStock() {
        services.inventory().viewStock(context.sessionId()).forEach(p -> io.println("- " + texts.adminLine(p)));
    }

    private void changeStock() {
        Optional<Product> product = io.choose("Change the stock of which product?",
                services.inventory().viewStock(context.sessionId()), texts::adminLine);
        if (product.isPresent()) {
            int change = io.promptInt("Change (use a negative number to decrease)");
            InventoryLogEntry entry = services.inventory().changeStock(context.sessionId(),
                    product.get().getId(), change);
            io.println("Stock changed: " + CliFormatter.logLine(entry));
        }
    }

    private void showLog() {
        List<InventoryLogEntry> log = services.inventory().getLog(context.sessionId());
        if (log.isEmpty()) {
            io.println("The log is empty.");
            return;
        }
        log.forEach(e -> io.println("- " + CliFormatter.logLine(e)));
    }

    private void createProduct() {
        Optional<Category> category = chooseCategory();
        if (category.isPresent()) {
            ProductDetails details = readProductDetails(Optional.empty(), category.get());
            Product product = services.productAdmin().createProduct(context.sessionId(), details);
            io.println("Product created with id " + product.getId() + ".");
        }
    }

    private void editProduct() {
        Optional<Product> product = io.choose("Edit which product?",
                services.productAdmin().getAllProducts(context.sessionId()), texts::adminLine);
        if (product.isEmpty()) {
            return;
        }
        Optional<Category> category = chooseCategory();
        if (category.isPresent()) {
            ProductDetails details = readProductDetails(Optional.of(product.get().getDetails()), category.get());
            services.productAdmin().updateProduct(context.sessionId(), product.get().getId(), details);
            io.println("The product was updated.");
        }
    }

    private void deactivateProduct() {
        Optional<Product> product = io.choose("Deactivate which product?",
                services.productAdmin().getAllProducts(context.sessionId()), texts::adminLine);
        if (product.isPresent() && io.confirm("Deactivate '" + product.get().getName() + "'?")) {
            services.productAdmin().deactivateProduct(context.sessionId(), product.get().getId());
            io.println("The product was deactivated. Old orders are not changed.");
        }
    }

    private void manageOrders() {
        List<Optional<OrderStatus>> filters = List.of(Optional.empty(), Optional.of(OrderStatus.UNPAID),
                Optional.of(OrderStatus.PAID));
        Optional<Optional<OrderStatus>> filter = io.choose("Show which orders?", filters,
                f -> f.map(OrderStatus::name).orElse("ALL"));
        if (filter.isEmpty()) {
            return;
        }
        List<Order> orders = services.orders().getAllOrders(context.sessionId(), filter.get());
        io.choose("Orders:", orders, CliFormatter::orderLine).ifPresent(this::showOrder);
    }

    private void showOrder(Order order) {
        io.println(CliFormatter.orderDetails(order));
        services.payments().getPaymentsForAdmin(context.sessionId(), order.getId())
                .forEach(p -> io.println("  " + CliFormatter.adminPaymentLine(p)));
    }

    private Optional<Category> chooseCategory() {
        return io.choose("Category:", services.catalog().getActiveCategories(), Category::getName);
    }

    private ProductDetails readProductDetails(Optional<ProductDetails> old, Category category) {
        String name = io.promptWithDefault("Name", old.map(ProductDetails::name).orElse(""));
        String description = io.promptWithDefault("Description", old.map(ProductDetails::description).orElse(""));
        String brand = io.promptWithDefault("Brand", old.map(ProductDetails::brand).orElse(""));
        Money price = Money.parse(io.promptWithDefault("Price", old.map(d -> d.price().toString()).orElse("")));
        int stock = io.promptIntWithDefault("Stock", old.map(ProductDetails::stock).orElse(0));
        String images = io.promptWithDefault("Image URLs (comma separated)",
                old.map(d -> String.join(", ", d.imageUrls())).orElse(""));
        return new ProductDetails(name, description, brand, price, stock, category.getId(), splitImageUrls(images));
    }

    private List<String> splitImageUrls(String text) {
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(url -> !url.isEmpty())
                .toList();
    }
}