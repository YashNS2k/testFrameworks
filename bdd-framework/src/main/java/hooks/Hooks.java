package hooks;

import api.AuthHelper;
import driver.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.Logger;
import utils.LoggerUtil;
import utils.RetryTracker;
import utils.ScreenshotUtils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Cucumber lifecycle hooks. The Cucumber equivalent of TestNG's
 * @BeforeMethod / @AfterMethod.
 *
 * @Before runs before EVERY scenario, @After runs after.
 * Hooks can be tagged: @Before("@api-login") only runs for scenarios tagged @api-login.
 *
 * Order matters: lower 'order' number runs first in @Before, last in @After.
 *
 * Retry tracking:
 *   We can't directly hook into "scenario was retried" from Cucumber, so we
 *   keep a counter of failures per scenario name. If the same scenario fails
 *   then later passes, we mark it as "recovered on retry" → flaky.
 */
public class Hooks {

    private static final Logger log = LoggerUtil.getLogger(Hooks.class);

    // Tracks fail counts per scenario so we can detect a retry-pass
    private static final ConcurrentHashMap<String, AtomicInteger> failureCounts = new ConcurrentHashMap<>();

    @Before(order = 0)
    public void initDriver(Scenario scenario) {
        log.info("════ START Scenario: {} | thread={}",
                scenario.getName(), Thread.currentThread().getName());
        DriverFactory.initDriver();
    }

    /**
     * Scenarios tagged @api-login skip the UI login by injecting cookies.
     * Useful for any scenario where login is NOT the thing being tested.
     */
    @Before(value = "@api-login", order = 10)
    public void apiLoginShortcut() {
        log.info("@api-login tag detected — bypassing UI login");
        AuthHelper.loginViaApi("standard_user", "secret_sauce");
    }

    @After(order = 10)
    public void captureFailureEvidence(Scenario scenario) {
        String name = scenario.getName();

        if (scenario.isFailed()) {
            log.error("✗ FAILED: {}", name);

            // Attach screenshot to Cucumber report
            try {
                byte[] png = ScreenshotUtils.captureAsBytes(DriverFactory.getDriver());
                scenario.attach(png, "image/png", "failure-screenshot");
                ScreenshotUtils.captureToFile(DriverFactory.getDriver(), name);
            } catch (Exception e) {
                log.error("Screenshot capture failed", e);
            }

            // Track for flaky-test report
            int attempt = failureCounts
                    .computeIfAbsent(name, k -> new AtomicInteger(0))
                    .incrementAndGet();
            RetryTracker.recordRetry(name, attempt, getStatusMessage(scenario));

        } else {
            // If this scenario had previously failed in this run, mark as recovered = flaky
            if (failureCounts.containsKey(name)) {
                RetryTracker.recordRecovery(name);
            }
            log.info("✓ PASSED: {}", name);
        }
    }

    @After(order = 0)
    public void quitDriver(Scenario scenario) {
        DriverFactory.quitDriver();
        log.info("════ END Scenario: {}\n", scenario.getName());
    }

    @AfterAll
    public static void flushFlakyReport() {
        RetryTracker.flush();
    }

    private static String getStatusMessage(Scenario scenario) {
        // Cucumber doesn't expose throwable directly — use scenario status as a proxy
        return "status=" + scenario.getStatus().name();
    }
}
