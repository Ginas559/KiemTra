package org.example.vendingmachine.state;

import java.math.BigDecimal;

import org.example.vendingmachine.model.Product;
import org.example.vendingmachine.payment.PaymentReceipt;
import org.example.vendingmachine.vending.VendingMachine;

public final class DispensingState implements MachineState {
    public static final DispensingState INSTANCE = new DispensingState();

    private DispensingState() {
    }

    @Override
    public void selectProduct(VendingMachine machine, String sku) {
        throw new IllegalStateException("Dispensing in progress");
    }

    @Override
    public void insertMoney(VendingMachine machine, BigDecimal amount) {
        throw new IllegalStateException("Dispensing in progress");
    }

    @Override
    public void dispense(VendingMachine machine) {
        Product selected = machine.getSelectedProduct();
        if (selected == null) {
            machine.refreshAvailabilityState();
            return;
        }
        PaymentReceipt receipt = machine.getPaymentStrategy().process(selected, machine.getCurrentBalance());
        machine.setLastReceipt(receipt);
        if (!receipt.isApproved()) {
            machine.setState(ProcessingPayment.INSTANCE);
            return;
        }
        boolean dispensed = machine.getInventory().dispense(selected);
        if (!dispensed) {
            machine.setState(OutOfStockState.INSTANCE);
            return;
        }
        machine.clearTransaction();
        machine.refreshAvailabilityState();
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
        return "DispensingState";
    }
}

