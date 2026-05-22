package driver;

import enums.BrowserType;
import org.openqa.selenium.WebDriver;
import utils.ConfigReader;

/**
 * Thread-safe driver holder. THE most important class for parallel execution.
 *
 * Interview talking points:
 * - Why ThreadLocal: each TestNG thread gets its OWN driver instance.
 *   Without this, parallel tests share a single driver and clobber each other.
 * - Why remove() in quitDriver: prevents memory leak on thread reuse
 *   (TestNG reuses threads from a pool — stale ThreadLocal = leak)
 * - Static methods: no need to instantiate, accessed globally
 */
public class DriverFactory {

    private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    public static void initDriver() {
        String browserName = ConfigReader.get("browser", "CHROME").toUpperCase();
        boolean headless = Boolean.parseBoolean(ConfigReader.get("headless", "false"));
        BrowserType browser = BrowserType.valueOf(browserName);

        WebDriver driver = DriverManager.createDriver(browser, headless);
        driverThread.set(driver);
    }

    public static WebDriver getDriver() {
        WebDriver driver = driverThread.get();
        if (driver == null) {
            throw new IllegalStateException("Driver not initialized for this thread. Call initDriver() first.");
        }
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = driverThread.get();
        if (driver != null) {
            driver.quit();
            driverThread.remove();   // critical — prevents memory leak in thread pool
        }
    }
}
