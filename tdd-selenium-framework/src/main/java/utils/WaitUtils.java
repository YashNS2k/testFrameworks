package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Wrapper around Selenium waits.
 *
 * Interview talking points:
 * - Implicit wait: set once on driver, applies to ALL findElement calls.
 *   Problem: hides timing issues and adds time even when element is ready.
 * - Explicit wait: WebDriverWait + ExpectedConditions — wait for SPECIFIC condition.
 *   Best practice: prefer explicit over implicit. Never mix them (causes unpredictable timing).
 * - Fluent wait: like explicit but with polling interval + ignore exception list.
 */
public class WaitUtils {

    private static final int DEFAULT_TIMEOUT = Integer.parseInt(
            ConfigReader.get("explicitWait", "20"));

    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        return new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT))
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static boolean waitForInvisibility(WebDriver driver, By locator) {
        return new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT))
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static boolean waitForUrlContains(WebDriver driver, String fragment) {
        return new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT))
                .until(ExpectedConditions.urlContains(fragment));
    }
}
