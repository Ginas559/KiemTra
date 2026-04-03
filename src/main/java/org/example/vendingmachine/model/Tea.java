package org.example.vendingmachine.model;

import java.math.BigDecimal;

public final class Tea extends Product {
    public Tea() {
        this(new BigDecimal("2.50"));
    }

    public Tea(BigDecimal price) {
        super("TEA", "Tea", price);
    }
}

