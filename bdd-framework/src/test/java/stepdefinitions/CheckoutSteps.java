package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import pages.CartPage;
import pages.CheckoutPage;
import pages.InventoryPage;
import utils.LoggerUtil;

public class CheckoutSteps {

    private static final Logger log = LoggerUtil.getLogger(CheckoutSteps.class);

    private InventoryPage inventoryPage;
    private CartPage cartPage;
    private CheckoutPage checkoutPage;

    @Given("I am on the inventory page")
    public void iAmOnInventory() {
        // Tag @api-login already ran in Hooks — driver is sitting on /inventory.html
        inventoryPage = new InventoryPage();
        Assert.assertTrue(inventoryPage.isLoaded(),
                "Inventory page not loaded — did @api-login hook run?");
    }

    @When("I add {string} to the cart")
    public void iAddToCart(String itemName) {
        inventoryPage.addItemToCart(itemName);
    }

    @When("I open the cart")
    public void iOpenCart() {
        cartPage = inventoryPage.openCart();
    }

    @And("I proceed to checkout")
    public void iProceedToCheckout() {
        checkoutPage = cartPage.proceedToCheckout();
    }

    @And("I fill checkout details {string} {string} {string}")
    public void iFillCheckoutDetails(String first, String last, String postal) {
        checkoutPage.fillDetails(first, last, postal);
    }

    @And("I click continue")
    public void iClickContinue() {
        checkoutPage.clickContinue();
    }

    @And("I click finish")
    public void iClickFinish() {
        checkoutPage.clickFinish();
    }

    @Then("I should see the order confirmation {string}")
    public void orderConfirmationShouldBe(String expected) {
        Assert.assertEquals(checkoutPage.getConfirmationMessage(), expected);
    }

    @Then("the cart count should be {int}")
    public void cartCountShouldBe(int expected) {
        Assert.assertEquals(inventoryPage.getCartCount(), expected);
    }
}
