package org.example.vendingmachine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.example.vendingmachine.factory.DrinkFactory;
import org.example.vendingmachine.model.DrinkType;
import org.example.vendingmachine.model.Inventory;
import org.example.vendingmachine.model.Product;
import org.example.vendingmachine.observer.AdminNotification;
import org.example.vendingmachine.payment.EWalletPayment;
import org.example.vendingmachine.vending.VendingMachine;
import org.junit.jupiter.api.Test;

class VendingMachineTest {
    @Test
    void cashPurchaseShouldDispenseAndNotifyLowStock() {
        DrinkFactory factory = new DrinkFactory();
        Inventory inventory = new Inventory();
        AdminNotification adminNotification = new AdminNotification();
        inventory.addObserver(adminNotification);

        Product tea = factory.createDrink(DrinkType.TEA);
        inventory.restock(tea, 2);

        VendingMachine machine = new VendingMachine(inventory);
        machine.selectProduct(tea.getSku());
        machine.insertMoney(new BigDecimal("3.00"));

        assertEquals("ReadyState", machine.getCurrentStateName());
        assertEquals(1, inventory.getQuantity(tea));
        assertTrue(machine.getLastReceipt().isApproved());
        assertEquals(new BigDecimal("0.50"), machine.getLastReceipt().getChange());
        assertTrue(adminNotification.getMessages().contains("Low stock: Tea remaining=1"));
    }

    @Test
    void eWalletPurchaseShouldRequireExactAmount() {
        DrinkFactory factory = new DrinkFactory();
        Inventory inventory = new Inventory();
        Product mineralWater = factory.createDrink(DrinkType.MINERAL_WATER);
        inventory.restock(mineralWater, 1);

        VendingMachine machine = new VendingMachine(inventory, new EWalletPayment());
        machine.selectProduct(mineralWater.getSku());
        machine.insertMoney(new BigDecimal("1.25"));

        assertEquals("OutOfStockState", machine.getCurrentStateName());
        assertEquals(0, inventory.getQuantity(mineralWater));
        assertTrue(machine.getLastReceipt().isApproved());
        assertEquals(new BigDecimal("0.00"), machine.getLastReceipt().getChange());
    }

    @Test
    void selectingMissingStockShouldMoveToOutOfStockState() {
        DrinkFactory factory = new DrinkFactory();
        Inventory inventory = new Inventory();
        Product softDrink = factory.createDrink(DrinkType.SOFT_DRINK);
        inventory.restock(softDrink, 1);

        VendingMachine machine = new VendingMachine(inventory);
        machine.selectProduct(softDrink.getSku());
        machine.insertMoney(new BigDecimal("1.75"));

        assertEquals("OutOfStockState", machine.getCurrentStateName());
        assertEquals(0, inventory.getQuantity(softDrink));

        machine.selectProduct(softDrink.getSku());
        assertEquals("OutOfStockState", machine.getCurrentStateName());
        assertFalse(inventory.isAvailable(softDrink));
    }
}

