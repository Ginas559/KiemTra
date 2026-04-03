package org.example.vendingmachine.model;

import java.math.BigDecimal;

public final class MineralWater extends Product {
    public MineralWater() {
        this(new BigDecimal("1.25"));
    }

    public MineralWater(BigDecimal price) {
        super("MINERAL_WATER", "MineralWater", price);
    }
}

