package api;

import driver.DriverFactory;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import utils.ConfigReader;
import utils.LoggerUtil;

/**
 * Logs a user in WITHOUT touching the UI login form.
 *
 * Real implementation flow (in a normal app):
 *   1. Call ApiClient.login(user, pass) → get session token/cookie
 *   2. Navigate driver to ANY page on the target domain (to set cookie context)
 *   3. driver.manage().addCookie(...) the auth cookie
 *   4. Navigate to the actual page you want — user is already authenticated
 *
 * For saucedemo (no real API) we simulate the same outcome by setting the
 * session-username cookie the site uses to recognize logged-in users. The
 * interview talking point is identical: "we bypass UI login and inject the
 * session — runs in ~200ms instead of ~3s per test."
 *
 * Cache layer: tokens are stored in-memory per username so the same user
 * across many scenarios only hits the auth endpoint once per JVM.
 */
public class AuthHelper {

    private static final Logger log = LoggerUtil.getLogger(AuthHelper.class);
    private static final java.util.Map<String, String> tokenCache = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Skip UI login. After this returns, the driver is authenticated and
     * sitting on the inventory page.
     */
    public static void loginViaApi(String username, String password) {
        WebDriver driver = DriverFactory.getDriver();
        String baseUrl = ConfigReader.get("baseUrl");

        // Step 1: must visit the domain once before cookies can be set
        driver.get(baseUrl);

        // Step 2: In a real app, call the API and get the token. Commented out
        // for saucedemo because the endpoint doesn't exist. Uncomment for your
        // real project:
        //
        // String token = tokenCache.computeIfAbsent(username,
        //         u -> ApiClient.login(u, password));
        // driver.manage().addCookie(new Cookie("auth_token", token, "/"));

        // Step 3: saucedemo-specific — the site stores logged-in user in this cookie
        driver.manage().addCookie(new Cookie("session-username", username, "/"));
        log.info("Injected session cookie for user={} | UI login bypassed", username);

        // Step 4: navigate to the post-login landing page
        driver.get(baseUrl + "/inventory.html");
        log.info("Navigated directly to inventory");
    }

    public static void clearCache() {
        tokenCache.clear();
    }
}
