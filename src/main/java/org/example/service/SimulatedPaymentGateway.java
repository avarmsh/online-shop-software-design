package org.example.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.example.model.entity.Order;
import org.example.model.exception.ValidationException;
import org.example.model.vo.Money;
import org.example.model.vo.PaymentGatewayResult;

/** A simulated gateway; the next answer can be chosen. */
public class SimulatedPaymentGateway implements PaymentGateway, GatewaySimulation {

    /** The answer the gateway gives next; each constant builds its own answer. */
    public enum Scenario {
        SUCCESS {
            @Override
            PaymentGatewayResult respond(Order order, String reference) {
                return new PaymentGatewayResult(true, order.getTotalAmount(), reference);
            }
        },
        FAILURE {
            @Override
            PaymentGatewayResult respond(Order order, String reference) {
                return new PaymentGatewayResult(false, Money.ZERO, reference);
            }
        },
        WRONG_AMOUNT {
            @Override
            PaymentGatewayResult respond(Order order, String reference) {
                return new PaymentGatewayResult(true, order.getTotalAmount().plus(Money.of(1)), reference);
            }
        };

        abstract PaymentGatewayResult respond(Order order, String reference);
    }

    private Scenario scenario = Scenario.SUCCESS;

    public void setScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    @Override
    public List<String> scenarios() {
        List<String> names = new ArrayList<>();
        for (Scenario value : Scenario.values()) {
            names.add(value.name());
        }
        return names;
    }

    @Override
    public void selectScenario(String name) {
        for (Scenario value : Scenario.values()) {
            if (value.name().equals(name)) {
                scenario = value;
                return;
            }
        }
        throw new ValidationException("Unknown scenario: " + name);
    }

    @Override
    public PaymentGatewayResult charge(Order order) {
        String reference = "TRX-" + UUID.randomUUID().toString().substring(0, 8);
        return scenario.respond(order, reference);
    }
}