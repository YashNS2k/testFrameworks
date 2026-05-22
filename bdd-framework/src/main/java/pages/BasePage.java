package pages;

import driver.DriverFactory;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.LoggerUtil;
import utils.WaitUtils;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final Logger log = LoggerUtil.getLogger(this.getClass());

    protected BasePage() {
        this.driver = DriverFactory.getDriver();
    }

    protected void click(By locator) {
        log.debug("Click | {}", locator);
        WaitUtils.waitForClickable(driver, locator).click();
    }

    protected void type(By locator, String text) {
        log.debug("Type '{}' | {}", text, locator);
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
