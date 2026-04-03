package org.example.vendingmachine.state;

import java.math.BigDecimal;

import org.example.vendingmachine.model.Product;
import org.example.vendingmachine.vending.VendingMachine;

public interface MachineState {
    void selectProduct(VendingMachine machine, String sku);

    void insertMoney(VendingMachine machine, BigDecimal amount);

    void dispense(VendingMachine machine);

    void cancel(VendingMachine machine);

    void restock(VendingMachine machine, Product product, int quantity);

    String getName();
}

