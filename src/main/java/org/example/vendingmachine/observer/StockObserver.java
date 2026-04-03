package org.example.vendingmachine.observer;

import org.example.vendingmachine.model.Product;

public interface StockObserver {
    void onLowStock(Product product, int remainingQuantity);

    void onOutOfStock(Product product);
}

