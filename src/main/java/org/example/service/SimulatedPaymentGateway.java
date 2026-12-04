package org.example.service;

import java.util.UUID;
import org.example.model.entity.Order;
import org.example.model.vo.Money;
import org.example.model.vo.PaymentGatewayResult;

/** A simulated gateway; the next answer can be chosen. */
public class SimulatedPaymentGateway implements PaymentGateway {

    /** The answer the gateway gives next. */
    public enum Scenario { SUCCESS, FAILURE, WRONG_AMOUNT }

    private Scenario scenario = Scenario.SUCCESS;

    public void setScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    @Override
    public PaymentGatewayResult charge(Order order) {
        String reference = "TRX-" + UUID.randomUUID().toString().substring(0, 8);
        return switch (scenario) {
            case SUCCESS -> new PaymentGatewayResult(true, order.getTotalAmount(), reference);
            case FAILURE -> new PaymentGatewayResult(false, Money.ZERO, reference);
            case WRONG_AMOUNT -> new PaymentGatewayResult(true, order.getTotalAmount().plus(Money.of(1)), reference);
        };
    }
}
