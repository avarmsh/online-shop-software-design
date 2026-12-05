package org.example.service;

import org.example.model.entity.Order;

/** Finding one order for its owner or for the admin (used by payments). */
public interface OrderLookup {

    Order getOrderOf(String sessionId, String orderId);

    Order getOrderForAdmin(String sessionId, String orderId);
}