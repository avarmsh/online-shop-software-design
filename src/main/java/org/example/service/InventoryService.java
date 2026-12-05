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
import org.example.model.exception.NegativeStockException;
import org.example.model.vo.OrderItem;

/** Stock view and changes by the admin, recording sales and the change log. */
public class InventoryService implements StockControl {

    private final UserService userService;
    private final ProductLookup productLookup;
    private final ProductAdministration productAdministration;
    private final List<InventoryLogEntry> log = new ArrayList<>();
    private final IdGenerator ids = new IdGenerator("L");

    public InventoryService(UserService userService, ProductLookup productLookup,
                            ProductAdministration productAdministration) {
        this.userService = userService;
        this.productLookup = productLookup;
        this.productAdministration = productAdministration;
    }

    public List<Product> viewStock(String sessionId) {
        return productAdministration.getAllProducts(sessionId);
    }

    public InventoryLogEntry changeStock(String sessionId, String productId, int change) {
        Admin admin = userService.requireAdmin(sessionId);
        return applyChange(productId, change, StockChangeReason.ADMIN_CHANGE, admin.getId());
    }

    /** Rejects the payment before the gateway if any item is no longer in stock. */
    @Override
    public void ensureAvailable(List<OrderItem> items) {
        for (OrderItem item : items) {
            Product product = productLookup.getProduct(item.productId());
            if (product.getStock() < item.quantity().value()) {
                throw new InsufficientStockException(product.getName(), product.getStock());
            }
        }
    }

    @Override
    public void recordSale(String orderId, List<OrderItem> items) {
        // Check every item first, so a failure cannot leave only some of them changed.
        for (OrderItem item : items) {
            Product product = productLookup.getProduct(item.productId());
            if (product.getStock() < item.quantity().value()) {
                throw new NegativeStockException(product.getStock(), -item.quantity().value());
            }
        }
        for (OrderItem item : items) {
            applyChange(item.productId(), -item.quantity().value(), StockChangeReason.SALE, orderId);
        }
        for (OrderItem item : items) {
            Product product = productLookup.getProduct(item.productId());
            product.recordSale(item.quantity());
        }
    }

    public List<InventoryLogEntry> getLog(String sessionId) {
        userService.requireAdmin(sessionId);
        return Collections.unmodifiableList(log);
    }

    private InventoryLogEntry applyChange(String productId, int change, StockChangeReason reason,
                                          String sourceId) {
        Product product = productLookup.getProduct(productId);
        int before = product.getStock();
        product.changeStock(change);
        InventoryLogEntry entry = new InventoryLogEntry(ids.next(), productId, reason, sourceId, change,
                before, product.getStock(), LocalDateTime.now());
        log.add(entry);
        return entry;
    }
}