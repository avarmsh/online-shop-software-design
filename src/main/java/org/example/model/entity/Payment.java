package org.example.model.entity;

import java.time.LocalDateTime;
import org.example.model.enums.PaymentStatus;
import org.example.model.vo.AdminPaymentView;
import org.example.model.vo.Money;

/** The record of one payment attempt (successful or failed). */
public class Payment {

    private final String id;
    private final String orderId;
    private final Money amount;
    private final PaymentStatus status;
    private final String gatewayReference;
    private final LocalDateTime createdAt;

    private Payment(String id, String orderId, Money amount, PaymentStatus status, String gatewayReference,
                    LocalDateTime createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.status = status;
        this.gatewayReference = gatewayReference;
        this.createdAt = createdAt;
    }

    public static Payment successful(String id, String orderId, Money amount, String reference,
                                     LocalDateTime now) {
        return new Payment(id, orderId, amount, PaymentStatus.SUCCESSFUL, reference, now);
    }

    public static Payment failed(String id, String orderId, Money amount, String reference,
                                 LocalDateTime now) {
        return new Payment(id, orderId, amount, PaymentStatus.FAILED, reference, now);
    }

    /** The admin never sees the gateway reference. */
    public AdminPaymentView toAdminView() {
        return new AdminPaymentView(id, status, amount, createdAt);
    }

    public boolean isSuccessful() {
        return status == PaymentStatus.SUCCESSFUL;
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getGatewayReference() {
        return gatewayReference;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
