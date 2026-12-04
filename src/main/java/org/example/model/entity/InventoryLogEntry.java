package org.example.model.entity;

import java.time.LocalDateTime;
import org.example.model.enums.StockChangeReason;

/** One row of the stock change log (admin change or sale). */
public class InventoryLogEntry {

    private final String id;
    private final String productId;
    private final StockChangeReason reason;
    private final String sourceId;
    private final int change;
    private final int stockBefore;
    private final int stockAfter;
    private final LocalDateTime createdAt;

    public InventoryLogEntry(String id, String productId, StockChangeReason reason, String sourceId,
                             int change, int stockBefore, int stockAfter, LocalDateTime createdAt) {
        this.id = id;
        this.productId = productId;
        this.reason = reason;
        this.sourceId = sourceId;
        this.change = change;
        this.stockBefore = stockBefore;
        this.stockAfter = stockAfter;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public StockChangeReason getReason() {
        return reason;
    }

    public String getSourceId() {
        return sourceId;
    }

    public int getChange() {
        return change;
    }

    public int getStockBefore() {
        return stockBefore;
    }

    public int getStockAfter() {
        return stockAfter;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
