package org.example.vendingmachine.model;

import java.math.BigDecimal;

public final class SoftDrink extends Product {
    public SoftDrink() {
        this(new BigDecimal("1.75"));
    }

    public SoftDrink(BigDecimal price) {
        super("SOFT_DRINK", "SoftDrink", price);
    }
}

