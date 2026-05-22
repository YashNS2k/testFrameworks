package pages;

import org.openqa.selenium.By;
import utils.ConfigReader;

/**
 * Login page for saucedemo.com.
 *
 * Interview talking point:
 * - Locators are PRIVATE STATIC FINAL — centralized, no magic strings in tests.
 * - Public methods return Page Objects to enable fluent chaining:
 *   new LoginPage().login(...).addItemToCart(...)
 */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("user-name");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BTN = By.id("login-button");
    private static final By ERROR_MSG = By.cssSelector("[data-test='error']");

    public LoginPage open() {
        driver.get(ConfigReader.get("baseUrl"));
        return this;
    }

    public InventoryPage loginAs(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BTN);
        return new InventoryPage();
    }

    public void loginExpectingFailure(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BTN);
    }

    public String getErrorMessage() {
        return getText(ERROR_MSG);
    }
}
