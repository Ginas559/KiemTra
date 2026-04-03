package org.example.vendingmachine.state;

import java.math.BigDecimal;

import org.example.vendingmachine.model.Product;
import org.example.vendingmachine.vending.VendingMachine;

public final class ProcessingPayment implements MachineState {
    public static final ProcessingPayment INSTANCE = new ProcessingPayment();

    private ProcessingPayment() {
    }

    @Override
    public void selectProduct(VendingMachine machine, String sku) {
        throw new IllegalStateException("Complete or cancel the current selection first");
    }

    @Override
    public void insertMoney(VendingMachine machine, BigDecimal amount) {
        machine.addBalance(amount);
        Product selected = machine.getSelectedProduct();
        if (selected == null) {
            throw new IllegalStateException("No selected product available");
        }
        if (machine.getCurrentBalance().compareTo(selected.getPrice()) >= 0) {
            machine.setState(DispensingState.INSTANCE);
            machine.dispense();
        }
    }

    @Override
    public void dispense(VendingMachine machine) {
        Product selected = machine.getSelectedProduct();
        if (selected == null) {
            throw new IllegalStateException("No selected product available");
        }
        if (machine.getCurrentBalance().compareTo(selected.getPrice()) < 0) {
            throw new IllegalStateException("Payment is incomplete");
        }
        machine.setState(DispensingState.INSTANCE);
        machine.dispense();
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
        return "ProcessingPayment";
    }
}

