package org.example.vendingmachine.payment;

import java.math.BigDecimal;

import org.example.vendingmachine.model.Product;

public interface PaymentStrategy {
    PaymentReceipt process(Product product, BigDecimal amountTendered);

    String getMethodName();
}

