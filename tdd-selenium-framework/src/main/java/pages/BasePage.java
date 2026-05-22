package pages;

import driver.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.WaitUtils;

/**
 * Parent of all Page Objects. Holds shared element interactions.
 *
 * Interview talking points:
 * - POM principle: pages expose BUSINESS actions (login, addToCart),
 *   not raw selenium calls. Tests should never see driver/By directly.
 * - Every action waits for the element first — no Thread.sleep ever.
 * - getDriver() pulls from ThreadLocal — works correctly under parallel execution.
 */
public abstract class BasePage {

    protected WebDriver driver;

    protected BasePage() {
        this.driver = DriverFactory.getDriver();
    }

    protected void click(By locator) {
        WaitUtils.waitForClickable(driver, locator).click();
    }

    protected void type(By locator, String text) {
        WebElement el = WaitUtils.waitForVisibility(driver, locator);
        el.clear();
        el.sendKeys(text);
    }

    protected String getText(By locator) {
        return WaitUtils.waitForVisibility(driver, locator).getText();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return WaitUtils.waitForVisibility(driver, locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
