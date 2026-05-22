package driver;

import enums.BrowserType;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import utils.ConfigReader;
import utils.LoggerUtil;

import java.net.MalformedURLException;
import java.net.URL;

/**
 * Factory for creating WebDriver. Supports LOCAL and REMOTE (Grid / cloud).
 *
 * Interview talking point on Grid:
 * - When -Dremote=true, we build the same browser-specific capabilities
 *   but wrap them in a RemoteWebDriver pointing at the hub URL.
 * - Same code path runs against:
 *     * Selenium 4 Grid    (set hubUrl=http://localhost:4444/wd/hub)
 *     * BrowserStack       (hubUrl=https://USER:KEY@hub-cloud.browserstack.com/wd/hub)
 *     * Sauce Labs         (similar pattern)
 *     * LambdaTest         (similar pattern)
 * - Cloud-specific options (build name, test name, OS) added via capabilities.setCapability()
 */
public class DriverManager {

    private static final Logger log = LoggerUtil.getLogger(DriverManager.class);

    public static WebDriver createDriver(BrowserType browser, boolean headless, boolean remote) {
        MutableCapabilities options = buildOptions(browser, headless);

        if (remote) {
            return createRemoteDriver(options);
        }
        return createLocalDriver(browser, options);
    }

    private static MutableCapabilities buildOptions(BrowserType browser, boolean headless) {
        switch (browser) {
            case CHROME -> {
                ChromeOptions opts = new ChromeOptions();
                if (headless) {
                    opts.addArguments("--headless=new", "--disable-gpu", "--window-size=1920,1080");
                }
                opts.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--remote-allow-origins=*");
                return opts;
            }
            case FIREFOX -> {
                FirefoxOptions opts = new FirefoxOptions();
                if (headless) opts.addArguments("-headless");
                return opts;
            }
            case EDGE -> {
                EdgeOptions opts = new EdgeOptions();
                if (headless) opts.addArguments("--headless=new");
                return opts;
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
    }

    private static WebDriver createLocalDriver(BrowserType browser, MutableCapabilities options) {
        WebDriver driver;
        switch (browser) {
            case CHROME -> {
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver((ChromeOptions) options);
            }
            case FIREFOX -> {
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver((FirefoxOptions) options);
            }
            case EDGE -> {
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver((EdgeOptions) options);
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
        log.info("Created LOCAL {} driver", browser);
        driver.manage().window().maximize();
        return driver;
    }

    private static WebDriver createRemoteDriver(MutableCapabilities options) {
        String hubUrl = ConfigReader.get("hubUrl", "http://localhost:4444/wd/hub");
        try {
            log.info("Connecting to remote hub: {}", hubUrl);
            WebDriver driver = new RemoteWebDriver(new URL(hubUrl), options);
            driver.manage().window().maximize();
            return driver;
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid hub URL: " + hubUrl, e);
        }
    }
}
