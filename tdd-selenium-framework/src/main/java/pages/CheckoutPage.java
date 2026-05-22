package pages;

import org.openqa.selenium.By;

public class CheckoutPage extends BasePage {

    private static final By FIRST_NAME = By.id("first-name");
    private static final By LAST_NAME = By.id("last-name");
    private static final By POSTAL_CODE = By.id("postal-code");
    private static final By CONTINUE_BTN = By.id("continue");
    private static final By FINISH_BTN = By.id("finish");
    private static final By CONFIRM_HEADER = By.className("complete-header");

    public CheckoutPage fillDetails(String firstName, String lastName, String postal) {
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POSTAL_CODE, postal);
        return this;
    }

    public CheckoutPage clickContinue() {
        click(CONTINUE_BTN);
        return this;
    }

    public CheckoutPage clickFinish() {
        click(FINISH_BTN);
        return this;
    }

    public String getConfirmationMessage() {
        return getText(CONFIRM_HEADER);
    }
}
