package org.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.example.model.entity.Admin;
import org.example.model.entity.InventoryLogEntry;
import org.example.model.entity.Product;
import org.example.model.enums.StockChangeReason;
import org.example.model.exception.InsufficientStockException;
import org.example.model.vo.OrderItem;

/** Stock view and changes by the admin, recording sales and the change log. */
public class InventoryService {

    private final UserService userService;
    private final ProductService productService;
    private final List<InventoryLogEntry> log = new ArrayList<>();
    private final IdGenerator ids = new IdGenerator("L");

    public InventoryService(UserService userService, ProductService productService) {
        this.userService = userService;
        this.productService = productService;
    }

    public List<Product> viewStock(String sessionId) {
        return productService.getAllProducts(sessionId);
    }

    public InventoryLogEntry changeStock(String sessionId, String productId, int change) {
        Admin admin = userService.requireAdmin(sessionId);
        return applyChange(productId, change, StockChangeReason.ADMIN_CHANGE, admin.getId());
    }

    /** Rejects the payment before the gateway if any item is no longer in stock. */
    public void ensureAvailable(List<OrderItem> items) {
        for (OrderItem item : items) {
            Product product = productService.getProduct(item.productId());
            if (product.getStock() < item.quantity().value()) {
                throw new InsufficientStockException(product.getName(), product.getStock());
            }
        }
    }

    public void recordSale(String orderId, List<OrderItem> items) {
        for (OrderItem item : items) {
            applyChange(item.productId(), -item.quantity().value(), StockChangeReason.SALE, orderId);
        }
    }

    public List<InventoryLogEntry> getLog(String sessionId) {
        userService.requireAdmin(sessionId);
        return Collections.unmodifiableList(log);
    }

    private InventoryLogEntry applyChange(String productId, int change, StockChangeReason reason,
                                          String sourceId) {
        Product product = productService.getProduct(productId);
        int before = product.getStock();
        product.changeStock(change);
        InventoryLogEntry entry = new InventoryLogEntry(ids.next(), productId, reason, sourceId, change,
                before, product.getStock(), LocalDateTime.now());
        log.add(entry);
        return entry;
    }
}
