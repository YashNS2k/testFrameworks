package driver;

import enums.BrowserType;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import utils.ConfigReader;
import utils.LoggerUtil;

/**
 * ThreadLocal driver holder for parallel-safe execution.
 *
 * Selecting LOCAL vs REMOTE:
 *   -Dremote=true     → goes to Grid / cloud
 *   -Dremote=false    → runs on the local machine (default)
 */
public class DriverFactory {

    private static final Logger log = LoggerUtil.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    public static void initDriver() {
        String browserName = ConfigReader.get("browser", "CHROME").toUpperCase();
        boolean headless = ConfigReader.getBoolean("headless", false);
        boolean remote   = ConfigReader.getBoolean("remote", false);

        BrowserType browser = BrowserType.valueOf(browserName);
        WebDriver driver = DriverManager.createDriver(browser, headless, remote);
        driverThread.set(driver);

        log.info("Driver initialized | browser={} | headless={} | remote={} | thread={}",
                browser, headless, remote, Thread.currentThread().getName());
    }

    public static WebDriver getDriver() {
        WebDriver driver = driverThread.get();
        if (driver == null) {
            throw new IllegalStateException("Driver not initialized for thread: "
                    + Thread.currentThread().getName());
        }
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = driverThread.get();
        if (driver != null) {
            driver.quit();
            driverThread.remove();
            log.info("Driver quit and removed from ThreadLocal | thread={}",
                    Thread.currentThread().getName());
        }
    }
}
