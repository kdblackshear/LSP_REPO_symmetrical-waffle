package org.howard.edu.lsp.finalexam.question1;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class PaymentProcessor {
    private PaymentStrategy strategy;
    private final Map<String, PaymentStrategy> strategies = new HashMap<>();

    public PaymentProcessor() {
        registerStrategy("CREDIT", new CreditCardPayment());
        registerStrategy("PAYPAL", new PayPalPayment());
        registerStrategy("BANK", new BankTransferPayment());
    }

    protected final void registerStrategy(String type, PaymentStrategy paymentStrategy) {
        if (type != null && paymentStrategy != null) {
            strategies.put(type.toUpperCase(Locale.ROOT), paymentStrategy);
        }
    }

    public void setPaymentType(String paymentType) {
        if (paymentType == null) {
            throw new IllegalArgumentException("Unsupported payment type");
        }
        PaymentStrategy selected = strategies.get(paymentType.toUpperCase(Locale.ROOT));
        if (selected == null) {
            throw new IllegalArgumentException("Unsupported payment type");
        }
        this.strategy = selected;
    }

    public String processPayment(double amount) {
        if (strategy == null) {
            throw new IllegalStateException("Payment type has not been set");
        }
        return strategy.process(amount);
    }
}
