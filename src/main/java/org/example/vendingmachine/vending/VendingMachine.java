package org.example.vendingmachine.vending;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import org.example.vendingmachine.model.Inventory;
import org.example.vendingmachine.model.Product;
import org.example.vendingmachine.payment.CashPayment;
import org.example.vendingmachine.payment.PaymentReceipt;
import org.example.vendingmachine.payment.PaymentStrategy;
import org.example.vendingmachine.state.DispensingState;
import org.example.vendingmachine.state.MachineState;
import org.example.vendingmachine.state.OutOfStockState;
import org.example.vendingmachine.state.ProcessingPayment;
import org.example.vendingmachine.state.ReadyState;

public class VendingMachine {
    private final Inventory inventory;
    private MachineState state;
    private Product selectedProduct;
    private BigDecimal currentBalance = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private PaymentStrategy paymentStrategy;
    private PaymentReceipt lastReceipt;

    public VendingMachine(Inventory inventory) {
        this(inventory, new CashPayment());
    }

    public VendingMachine(Inventory inventory, PaymentStrategy paymentStrategy) {
        this.inventory = Objects.requireNonNull(inventory, "inventory must not be null");
        this.paymentStrategy = Objects.requireNonNull(paymentStrategy, "paymentStrategy must not be null");
        this.state = inventory.getAvailableProducts().isEmpty() ? OutOfStockState.INSTANCE : ReadyState.INSTANCE;
    }

    public synchronized void selectProduct(String sku) {
        state.selectProduct(this, sku);
    }

    public synchronized void insertMoney(BigDecimal amount) {
        state.insertMoney(this, amount);
    }

    public synchronized void dispense() {
        state.dispense(this);
    }

    public synchronized void cancel() {
        state.cancel(this);
    }

    public synchronized void restock(Product product, int quantity) {
        state.restock(this, product, quantity);
    }

    public synchronized Inventory getInventory() {
        return inventory;
    }

    public synchronized MachineState getState() {
        return state;
    }

    public synchronized String getCurrentStateName() {
        return state.getName();
    }

    public synchronized Product getSelectedProduct() {
        return selectedProduct;
    }

    public synchronized BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public synchronized PaymentStrategy getPaymentStrategy() {
        return paymentStrategy;
    }

    public synchronized void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = Objects.requireNonNull(paymentStrategy, "paymentStrategy must not be null");
    }

    public synchronized PaymentReceipt getLastReceipt() {
        return lastReceipt;
    }

    public synchronized void setLastReceipt(PaymentReceipt lastReceipt) {
        this.lastReceipt = lastReceipt;
    }

    public synchronized Product requireProduct(String sku) {
        return inventory.findBySku(sku)
                .orElseThrow(() -> new IllegalArgumentException("Unknown product SKU: " + sku));
    }

    public synchronized void setState(MachineState state) {
        this.state = Objects.requireNonNull(state, "state must not be null");
    }

    public synchronized void startTransaction(Product product) {
        this.selectedProduct = Objects.requireNonNull(product, "product must not be null");
        this.currentBalance = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.lastReceipt = null;
    }

    public synchronized void addBalance(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("amount must not be null");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        currentBalance = currentBalance.add(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public synchronized void clearTransaction() {
        selectedProduct = null;
        currentBalance = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public synchronized void refreshAvailabilityState() {
        if (selectedProduct != null && (state == ProcessingPayment.INSTANCE || state == DispensingState.INSTANCE)) {
            return;
        }
        state = inventory.getAvailableProducts().isEmpty() ? OutOfStockState.INSTANCE : ReadyState.INSTANCE;
    }

    @Override
    public synchronized String toString() {
        return "VendingMachine{" +
                "state=" + state.getName() +
                ", selectedProduct=" + selectedProduct +
                ", currentBalance=" + currentBalance +
                '}';
    }
}


