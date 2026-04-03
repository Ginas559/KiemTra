package org.example.vendingmachine.state;

import java.math.BigDecimal;

import org.example.vendingmachine.model.Product;
import org.example.vendingmachine.vending.VendingMachine;

public final class OutOfStockState implements MachineState {
    public static final OutOfStockState INSTANCE = new OutOfStockState();

    private OutOfStockState() {
    }

    @Override
    public void selectProduct(VendingMachine machine, String sku) {
        Product product = machine.requireProduct(sku);
        if (machine.getInventory().isAvailable(product)) {
            machine.startTransaction(product);
            machine.setState(ProcessingPayment.INSTANCE);
            return;
        }
        machine.startTransaction(product);
    }

    @Override
    public void insertMoney(VendingMachine machine, BigDecimal amount) {
        throw new IllegalStateException("Machine is out of stock");
    }

    @Override
    public void dispense(VendingMachine machine) {
        throw new IllegalStateException("Machine is out of stock");
    }

    @Override
    public void cancel(VendingMachine machine) {
        machine.clearTransaction();
        machine.refreshAvailabilityState();
    }

    @Override
    public void restock(VendingMachine machine, Product product, int quantity) {
        machine.getInventory().restock(product, quantity);
        machine.refreshAvailabilityState();
    }

    @Override
    public String getName() {
        return "OutOfStockState";
    }
}

