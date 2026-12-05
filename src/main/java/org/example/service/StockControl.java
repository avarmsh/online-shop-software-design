package org.example.service;

import java.util.List;
import org.example.model.vo.OrderItem;

/** What the payment needs from the stock: check before paying, record the sale after. */
public interface StockControl {

    /** Rejects the payment before the gateway if any item is no longer in stock. */
    void ensureAvailable(List<OrderItem> items);

    /** Reduces the stock, writes the stock log and counts the sale of each product. */
    void recordSale(String orderId, List<OrderItem> items);
}