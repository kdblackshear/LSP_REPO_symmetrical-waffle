package org.howard.edu.lsp.finalexam.question1;

public class CreditCardPayment implements PaymentStrategy {
    @Override
    public String process(double amount) {
        return "Credit Card payment: $" + amount;
    }
}