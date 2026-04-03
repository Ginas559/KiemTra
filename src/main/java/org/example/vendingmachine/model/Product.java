package org.example.vendingmachine.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public abstract class Product {
    private final String sku;
    private final String name;
    private final BigDecimal price;

    protected Product(String sku, String name, BigDecimal price) {
        this.sku = requireText(sku, "sku");
        this.name = requireText(name, "name");
        this.price = requireMoney(price, "price");
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static BigDecimal requireMoney(BigDecimal value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null");
        }
        if (value.signum() < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return name + " (" + sku + ", $" + price + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Product product = (Product) obj;
        return sku.equals(product.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), sku);
    }
}

