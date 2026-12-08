package org.howard.edu.lsp.finalexam.question1;

public class BankTransferPayment implements PaymentStrategy {
    @Override
    public String process(double amount) {
        return "Bank Transfer payment: $" + amount;
    }
}