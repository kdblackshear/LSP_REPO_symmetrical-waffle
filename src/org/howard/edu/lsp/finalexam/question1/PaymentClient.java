package org.howard.edu.lsp.finalexam.question1;

public class PaymentClient {
    public static void main(String[] args) {
        PaymentProcessor processor = new PaymentProcessor();

        processor.setPaymentType("CREDIT");
        System.out.println(processor.processPayment(100.0));

        processor.setPaymentType("PAYPAL");
        System.out.println(processor.processPayment(50.5));

        processor.setPaymentType("BANK");
        System.out.println(processor.processPayment(250.0));
    }
}