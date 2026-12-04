package org.example.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.vo.AdminPaymentView;
import org.example.model.vo.PaymentGatewayResult;

/** Coordinates payment with the gateway, records the result and reduces the stock after success. */
public class PaymentService {

    private final OrderService orderService;
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final List<Payment> payments = new ArrayList<>();
    private final IdGenerator ids = new IdGenerator("Y");

    public PaymentService(OrderService orderService, ProductService productService,
                          InventoryService inventoryService) {
        this.orderService = orderService;
        this.productService = productService;
        this.inventoryService = inventoryService;
    }

    public Payment pay(String sessionId, String orderId, PaymentGateway gateway) {
        Order order = orderService.getOrderOf(sessionId, orderId);
        order.ensurePayable();
        inventoryService.ensureAvailable(order.getItems());
        PaymentGatewayResult result = gateway.charge(order);
        LocalDateTime now = LocalDateTime.now();
        if (!result.successful()) {
            return record(Payment.failed(ids.next(), order.getId(), order.getTotalAmount(),
                    result.reference(), now));
        }
        if (!order.acceptsAmount(result.paidAmount())) {
            record(Payment.failed(ids.next(), order.getId(), result.paidAmount(), result.reference(), now));
            throw new org.example.model.exception.PaymentMismatchException();
        }
        inventoryService.recordSale(order.getId(), order.getItems());
        productService.recordSales(order.getItems());
        order.markPaid();
        return record(Payment.successful(ids.next(), order.getId(), result.paidAmount(),
                result.reference(), now));
    }

    public List<Payment> getPaymentsOf(String sessionId, String orderId) {
        Order order = orderService.getOrderOf(sessionId, orderId);
        return paymentsOf(order.getId());
    }

    public List<AdminPaymentView> getPaymentsForAdmin(String sessionId, String orderId) {
        Order order = orderService.getOrderForAdmin(sessionId, orderId);
        return paymentsOf(order.getId()).stream().map(Payment::toAdminView).toList();
    }

    private List<Payment> paymentsOf(String orderId) {
        return payments.stream().filter(p -> p.getOrderId().equals(orderId)).toList();
    }

    private Payment record(Payment payment) {
        payments.add(payment);
        return payment;
    }
}
