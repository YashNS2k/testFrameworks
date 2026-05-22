package pages;

import org.openqa.selenium.By;
import utils.ConfigReader;

public class LoginPage extends BasePage {

    private static final By USERNAME  = By.id("user-name");
    private static final By PASSWORD  = By.id("password");
    private static final By LOGIN_BTN = By.id("login-button");
    private static final By ERROR_MSG = By.cssSelector("[data-test='error']");

    public LoginPage open() {
        log.info("Opening login page");
        driver.get(ConfigReader.get("baseUrl"));
        return this;
    }

    public InventoryPage loginAs(String username, String password) {
        log.info("UI login | user={}", username);
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BTN);
        return new InventoryPage();
    }

    public LoginPage loginExpectingFailure(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BTN);
        return this;
    }

    public String getErrorMessage() {
        return getText(ERROR_MSG);
    }
}
