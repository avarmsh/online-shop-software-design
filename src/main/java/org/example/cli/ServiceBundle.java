package org.example.cli;

import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordResetService;
import org.example.service.PaymentGateway;
import org.example.service.PaymentService;
import org.example.service.ProductAdministration;
import org.example.service.ProductCatalog;
import org.example.service.ReviewService;
import org.example.service.SentMessageLog;
import org.example.service.UserService;

/** All services, given together to the CLI classes. */
public record ServiceBundle(UserService users, AuthService auth, PasswordResetService passwordReset,
                            AddressService addresses, ProductCatalog catalog, ProductAdministration productAdmin,
                            CartService carts, OrderService orders, PaymentService payments, ReviewService reviews,
                            InventoryService inventory, SentMessageLog messageLog, PaymentGateway gateway) {
}