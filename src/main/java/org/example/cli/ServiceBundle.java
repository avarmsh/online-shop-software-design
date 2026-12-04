package org.example.cli;

import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.InventoryService;
import org.example.service.NotificationService;
import org.example.service.OrderService;
import org.example.service.PaymentGateway;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.UserService;

/** All services, given together to the CLI classes. */
public record ServiceBundle(UserService users, AuthService auth, AddressService addresses,
                            ProductService products, CartService carts, OrderService orders,
                            PaymentService payments, ReviewService reviews, InventoryService inventory,
                            NotificationService notifications, PaymentGateway gateway) {
}
