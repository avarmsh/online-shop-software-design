package org.example.service;

import org.example.model.entity.Order;
import org.example.model.vo.PaymentGatewayResult;

/** Interface of the external payment gateway. */
public interface PaymentGateway {

    PaymentGatewayResult charge(Order order);
}
