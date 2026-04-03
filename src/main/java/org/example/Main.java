package org.example;

import java.math.BigDecimal;

import org.example.vendingmachine.factory.DrinkFactory;
import org.example.vendingmachine.model.DrinkType;
import org.example.vendingmachine.model.Inventory;
import org.example.vendingmachine.model.Product;
import org.example.vendingmachine.observer.AdminNotification;
import org.example.vendingmachine.payment.CashPayment;
import org.example.vendingmachine.payment.EWalletPayment;
import org.example.vendingmachine.vending.VendingMachine;

public class Main {
    public static void main(String[] args) {
        DrinkFactory factory = new DrinkFactory();
        Inventory inventory = new Inventory();
        AdminNotification adminNotification = new AdminNotification();
        inventory.addObserver(adminNotification);

        Product tea = factory.createDrink(DrinkType.TEA);
        Product softDrink = factory.createDrink(DrinkType.SOFT_DRINK);
        Product mineralWater = factory.createDrink(DrinkType.MINERAL_WATER);

        inventory.restock(tea, 2);
        inventory.restock(softDrink, 1);
        inventory.restock(mineralWater, 1);

        VendingMachine machine = new VendingMachine(inventory, new CashPayment());

        System.out.println("Initial state: " + machine.getCurrentStateName());
        System.out.println("Available products: " + inventory.getAvailableProducts());

        machine.selectProduct(tea.getSku());
        machine.insertMoney(new BigDecimal("3.00"));
        System.out.println("After tea purchase: " + machine.getCurrentStateName());
        System.out.println("Last receipt: " + machine.getLastReceipt());

        machine.setPaymentStrategy(new EWalletPayment());
        machine.selectProduct(softDrink.getSku());
        machine.insertMoney(new BigDecimal("1.75"));
        System.out.println("After soft drink purchase: " + machine.getCurrentStateName());
        System.out.println("Last receipt: " + machine.getLastReceipt());

        machine.selectProduct(mineralWater.getSku());
        machine.cancel();
        System.out.println("After cancel: " + machine.getCurrentStateName());

        System.out.println("Admin notifications: " + adminNotification.getMessages());
    }
}