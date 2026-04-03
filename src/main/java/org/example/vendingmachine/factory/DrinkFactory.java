package org.example.vendingmachine.factory;

import java.math.BigDecimal;

import org.example.vendingmachine.model.DrinkType;
import org.example.vendingmachine.model.MineralWater;
import org.example.vendingmachine.model.Product;
import org.example.vendingmachine.model.SoftDrink;
import org.example.vendingmachine.model.Tea;

public class DrinkFactory {
    public Product createDrink(DrinkType type) {
        return switch (type) {
            case TEA -> new Tea();
            case SOFT_DRINK -> new SoftDrink();
            case MINERAL_WATER -> new MineralWater();
        };
    }

    public Product createDrink(DrinkType type, BigDecimal price) {
        return switch (type) {
            case TEA -> new Tea(price);
            case SOFT_DRINK -> new SoftDrink(price);
            case MINERAL_WATER -> new MineralWater(price);
        };
    }
}

