package org.example.vendingmachine.state;

import java.math.BigDecimal;

import org.example.vendingmachine.model.Product;
import org.example.vendingmachine.vending.VendingMachine;

public final class ReadyState implements MachineState {
    public static final ReadyState INSTANCE = new ReadyState();

    private ReadyState() {
    }

    @Override
    public void selectProduct(VendingMachine machine, String sku) {
        Product product = machine.requireProduct(sku);
        machine.startTransaction(product);
        if (machine.getInventory().isAvailable(product)) {
            machine.setState(ProcessingPayment.INSTANCE);
        } else {
            machine.setState(OutOfStockState.INSTANCE);
        }
    }

    @Override
    public void insertMoney(VendingMachine machine, BigDecimal amount) {
        throw new IllegalStateException("Select a product before inserting money");
    }

    @Override
    public void dispense(VendingMachine machine) {
        throw new IllegalStateException("No active transaction to dispense");
    }

    @Override
    public void cancel(VendingMachine machine) {
        machine.clearTransaction();
        machine.refreshAvailabilityState();
    }

    @Override
    public void restock(VendingMachine machine, Product product, int quantity) {
        machine.getInventory().restock(product, quantity);
    }

    @Override
    public String getName() {
        return "ReadyState";
    }
}

