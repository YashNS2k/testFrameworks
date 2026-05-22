package base;

import driver.DriverFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Parent class for all test classes. Manages driver lifecycle.
 *
 * Interview talking points:
 * - @BeforeMethod (not @BeforeClass) — fresh driver per test = isolation.
 *   Slower, but no cookie/state leakage between tests.
 * - @AfterMethod(alwaysRun = true) — quit driver even if @BeforeMethod fails,
 *   otherwise zombie browser processes pile up on CI.
 * - We don't store driver as instance variable — pull from ThreadLocal each time
 *   so parallel runs don't share.
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }
}
