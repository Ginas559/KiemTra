package org.example.vendingmachine.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.example.vendingmachine.observer.StockObserver;

public class Inventory {
    private final Map<String, Product> catalog = new LinkedHashMap<>();
    private final Map<String, Integer> quantities = new LinkedHashMap<>();
    private final List<StockObserver> observers = new ArrayList<>();
    private final int lowStockThreshold;

    public Inventory() {
        this(1);
    }

    public Inventory(int lowStockThreshold) {
        if (lowStockThreshold < 0) {
            throw new IllegalArgumentException("lowStockThreshold must not be negative");
        }
        this.lowStockThreshold = lowStockThreshold;
    }

    public synchronized void addObserver(StockObserver observer) {
        observers.add(Objects.requireNonNull(observer, "observer must not be null"));
    }

    public synchronized void removeObserver(StockObserver observer) {
        observers.remove(observer);
    }

    public synchronized void register(Product product) {
        Objects.requireNonNull(product, "product must not be null");
        catalog.putIfAbsent(product.getSku(), product);
        quantities.putIfAbsent(product.getSku(), 0);
    }

    public synchronized void restock(Product product, int quantity) {
        Objects.requireNonNull(product, "product must not be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        register(product);
        quantities.merge(product.getSku(), quantity, Integer::sum);
    }

    public synchronized boolean dispense(Product product) {
        Objects.requireNonNull(product, "product must not be null");
        String sku = product.getSku();
        int available = quantities.getOrDefault(sku, 0);
        if (available <= 0) {
            return false;
        }
        int remaining = available - 1;
        quantities.put(sku, remaining);
        notifyObservers(product, remaining);
        return true;
    }

    public synchronized int getQuantity(Product product) {
        Objects.requireNonNull(product, "product must not be null");
        return quantities.getOrDefault(product.getSku(), 0);
    }

    public synchronized int getQuantity(String sku) {
        return quantities.getOrDefault(sku, 0);
    }

    public synchronized boolean isAvailable(Product product) {
        return getQuantity(product) > 0;
    }

    public synchronized Optional<Product> findBySku(String sku) {
        if (sku == null || sku.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(catalog.get(sku));
    }

    public synchronized List<Product> getAvailableProducts() {
        List<Product> available = new ArrayList<>();
        for (Map.Entry<String, Product> entry : catalog.entrySet()) {
            if (quantities.getOrDefault(entry.getKey(), 0) > 0) {
                available.add(entry.getValue());
            }
        }
        return Collections.unmodifiableList(available);
    }

    public synchronized Map<Product, Integer> snapshot() {
        Map<Product, Integer> snapshot = new LinkedHashMap<>();
        for (Map.Entry<String, Product> entry : catalog.entrySet()) {
            snapshot.put(entry.getValue(), quantities.getOrDefault(entry.getKey(), 0));
        }
        return Collections.unmodifiableMap(snapshot);
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    private void notifyObservers(Product product, int remaining) {
        if (remaining == 0) {
            for (StockObserver observer : observers) {
                observer.onOutOfStock(product);
            }
            return;
        }
        if (remaining <= lowStockThreshold) {
            for (StockObserver observer : observers) {
                observer.onLowStock(product, remaining);
            }
        }
    }
}

