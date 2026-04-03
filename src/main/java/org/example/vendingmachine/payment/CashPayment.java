package org.example.vendingmachine.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.example.vendingmachine.model.Product;

public class CashPayment implements PaymentStrategy {
    @Override
    public PaymentReceipt process(Product product, BigDecimal amountTendered) {
        BigDecimal due = product.getPrice();
        BigDecimal tendered = normalize(amountTendered);
        if (tendered.compareTo(due) < 0) {
            return new PaymentReceipt(getMethodName(), due, tendered, BigDecimal.ZERO,
                    false, "Insufficient cash for " + product.getName());
        }
        BigDecimal change = tendered.subtract(due).setScale(2, RoundingMode.HALF_UP);
        return new PaymentReceipt(getMethodName(), due, tendered, change,
                true, "Cash payment accepted for " + product.getName());
    }

    @Override
    public String getMethodName() {
        return "CashPayment";
    }

    private static BigDecimal normalize(BigDecimal value) {
        if (value == null) {
            throw new IllegalArgumentException("amountTendered must not be null");
        }
        if (value.signum() < 0) {
            throw new IllegalArgumentException("amountTendered must not be negative");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}

