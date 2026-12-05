package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import org.example.model.entity.Cart;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.exception.ValidationException;
import org.example.model.vo.AddressDetails;
import org.example.model.vo.Money;
import org.example.model.vo.PaymentGatewayResult;
import org.example.model.vo.ProductDetails;
import org.example.model.vo.Quantity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Checks the answers of the simulated gateway and the choice of the next answer. */
class SimulatedPaymentGatewayTest {

    private SimulatedPaymentGateway gateway;
    private Order order;

    @BeforeEach
    void setUp() {
        gateway = new SimulatedPaymentGateway();

        ProductDetails details = new ProductDetails("Laptop", "A laptop", "Acme", Money.of(1000), 5, "C1",
                List.of());
        Product laptop = new Product("P1", details, LocalDateTime.now());
        Cart cart = new Cart("U1");
        cart.addProduct(laptop, Quantity.of(2));
        AddressDetails address = AddressDetails.of("Home", "Ali Rezai", "09121234567", "Iran", "Tehran",
                "Valiasr St 1", "1234567890");
        order = Order.place("O1", cart, address, LocalDateTime.now());
    }

    @Test
    void defaultAnswerIsSuccessWithTheOrderAmount() {
        PaymentGatewayResult result = gateway.charge(order);

        assertTrue(result.successful());
        assertEquals(Money.of(2000), result.paidAmount());
        assertTrue(result.reference().startsWith("TRX-"));
        assertEquals(12, result.reference().length());
    }

    @Test
    void failureAnswerPaysNothing() {
        gateway.setScenario(SimulatedPaymentGateway.Scenario.FAILURE);

        PaymentGatewayResult result = gateway.charge(order);

        assertFalse(result.successful());
        assertEquals(Money.ZERO, result.paidAmount());
    }

    @Test
    void wrongAmountAnswerPaysOneMore() {
        gateway.setScenario(SimulatedPaymentGateway.Scenario.WRONG_AMOUNT);

        PaymentGatewayResult result = gateway.charge(order);

        assertTrue(result.successful());
        assertEquals(Money.of(2001), result.paidAmount());
    }

    @Test
    void scenariosKeepTheEnumOrder() {
        assertEquals(List.of("SUCCESS", "FAILURE", "WRONG_AMOUNT"), gateway.scenarios());
    }

    @Test
    void selectedScenarioChangesTheNextAnswer() {
        gateway.selectScenario("FAILURE");

        assertFalse(gateway.charge(order).successful());
    }

    @Test
    void invalidNameIsRejectedAndTheSelectionStays() {
        gateway.selectScenario("FAILURE");

        assertThrows(ValidationException.class, () -> gateway.selectScenario("UNKNOWN"));
        assertThrows(ValidationException.class, () -> gateway.selectScenario("success"));
        assertThrows(ValidationException.class, () -> gateway.selectScenario(null));

        assertFalse(gateway.charge(order).successful());
    }
}