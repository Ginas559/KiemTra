package org.example.vendingmachine.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.example.vendingmachine.model.Product;

public class AdminNotification implements StockObserver {
    private final List<String> messages = new ArrayList<>();

    @Override
    public void onLowStock(Product product, int remainingQuantity) {
        messages.add("Low stock: " + product.getName() + " remaining=" + remainingQuantity);
    }

    @Override
    public void onOutOfStock(Product product) {
        messages.add("Out of stock: " + product.getName());
    }

    public List<String> getMessages() {
        return Collections.unmodifiableList(messages);
    }
}

