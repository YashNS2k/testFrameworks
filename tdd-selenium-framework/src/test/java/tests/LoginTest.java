package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;

public class LoginTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Valid login lands on Products page")
    public void validLoginShouldShowInventory() {
        InventoryPage inventory = new LoginPage()
                .open()
                .loginAs("standard_user", "secret_sauce");

        Assert.assertTrue(inventory.isLoaded(), "Inventory page did not load after login");
    }

    @Test(groups = {"regression"}, description = "Invalid credentials show error")
    public void invalidLoginShouldShowError() {
        LoginPage login = new LoginPage().open();
        login.loginExpectingFailure("locked_out_user", "secret_sauce");

        Assert.assertTrue(
                login.getErrorMessage().contains("locked out"),
                "Expected lockout error not shown");
    }

    @Test(groups = {"regression"},
            dataProvider = "loginData",
            dataProviderClass = dataproviders.TestDataProvider.class,
            description = "Data-driven login from Excel")
    public void loginWithDataFromExcel(String username, String password, String expectedResult) {
        LoginPage login = new LoginPage().open();

        if ("success".equalsIgnoreCase(expectedResult)) {
            InventoryPage inv = login.loginAs(username, password);
            Assert.assertTrue(inv.isLoaded());
        } else {
            login.loginExpectingFailure(username, password);
            Assert.assertFalse(login.getErrorMessage().isEmpty());
        }
    }
}
