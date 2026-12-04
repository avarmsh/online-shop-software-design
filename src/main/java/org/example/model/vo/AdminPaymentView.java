package org.example.model.vo;

import java.time.LocalDateTime;
import org.example.model.enums.PaymentStatus;

/** The admin's view of a payment: status, amount and time, without the gateway reference. */
public record AdminPaymentView(String paymentId, PaymentStatus status, Money amount, LocalDateTime createdAt) {
}
