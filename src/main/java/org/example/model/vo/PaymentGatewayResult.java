package org.example.model.vo;

/** The answer of the payment gateway: success, paid amount and tracking reference. */
public record PaymentGatewayResult(boolean successful, Money paidAmount, String reference) {
}
