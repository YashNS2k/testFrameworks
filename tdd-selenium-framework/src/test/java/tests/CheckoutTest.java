package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.InventoryPage;
import pages.LoginPage;

public class CheckoutTest extends BaseTest {

    @Test(groups = {"smoke", "regression"},
            description = "End-to-end: login -> add item -> checkout -> confirm")
    public void endToEndCheckoutFlow() {
        InventoryPage inventory = new LoginPage()
                .open()
                .loginAs("standard_user", "secret_sauce");

        inventory.addItemToCart("sauce-labs-backpack");
        Assert.assertEquals(inventory.getCartCount(), 1, "Cart count mismatch");

        CartPage cart = inventory.openCart();
        Assert.assertTrue(cart.getCartItemNames().contains("Sauce Labs Backpack"));

        CheckoutPage checkout = cart.proceedToCheckout()
                .fillDetails("Test", "User", "500001")
                .clickContinue()
                .clickFinish();

        Assert.assertEquals(checkout.getConfirmationMessage(),
                "Thank you for your order!",
                "Order confirmation message mismatch");
    }
}
