package stepdefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import pages.InventoryPage;
import pages.LoginPage;
import utils.LoggerUtil;

/**
 * Step defs are the GLUE between Gherkin and Page Objects.
 *
 * Interview talking point: steps should NOT contain selenium calls.
 * They orchestrate page methods. If a step touches By, WebDriver, or
 * findElement — it's wrongly written.
 */
public class LoginSteps {

    private static final Logger log = LoggerUtil.getLogger(LoginSteps.class);

    private LoginPage loginPage;
    private InventoryPage inventoryPage;

    @Given("I am on the login page")
    public void iAmOnLoginPage() {
        loginPage = new LoginPage().open();
    }

    @When("I login with username {string} and password {string}")
    public void iLoginWith(String username, String password) {
        log.info("Step: login with user={}", username);
        try {
            inventoryPage = loginPage.loginAs(username, password);
        } catch (Exception e) {
            // Login failed — we're still on the login page; tests will assert error
            log.debug("Login submission did not navigate (expected for negative tests)");
        }
    }

    @Then("I should be redirected to the inventory page")
    public void inventoryShouldLoad() {
        Assert.assertNotNull(inventoryPage, "Did not navigate past login");
        Assert.assertTrue(inventoryPage.isLoaded(), "Inventory page did not load");
    }

    @Then("I should see an error message containing {string}")
    public void errorMessageContains(String fragment) {
        String actual = loginPage.getErrorMessage();
        Assert.assertTrue(actual.toLowerCase().contains(fragment.toLowerCase()),
                "Expected error containing '" + fragment + "' but got: " + actual);
    }

    @Then("the login result should be {string}")
    public void loginResultShouldBe(String expected) {
        if ("success".equalsIgnoreCase(expected)) {
            Assert.assertNotNull(inventoryPage, "Expected success but did not reach inventory");
            Assert.assertTrue(inventoryPage.isLoaded());
        } else {
            Assert.assertFalse(loginPage.getErrorMessage().isEmpty(),
                    "Expected failure with error message");
        }
    }
}
