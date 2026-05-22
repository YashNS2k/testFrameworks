package listeners;

import com.aventstack.extentreports.ExtentTest;
import driver.DriverFactory;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.ExtentManager;
import utils.ScreenshotUtils;

/**
 * Hooks into TestNG lifecycle to:
 *  - Create an ExtentTest entry per @Test method
 *  - Capture screenshot on failure
 *  - Flush the Extent report at the end of the suite
 *
 * Interview talking points:
 * - ITestListener is THE most-asked TestNG listener interface
 * - onTestFailure runs BEFORE @AfterMethod, so driver is still alive — screenshot works
 * - extent.flush() at suite end writes the HTML file. Without it, you get a blank report.
 */
public class TestListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = ExtentManager.getInstance().createTest(result.getMethod().getMethodName());
        ExtentManager.setTest(test);
        test.info("Starting test: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentManager.getTest().pass("Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        test.fail(result.getThrowable());

        try {
            String path = ScreenshotUtils.capture(
                    DriverFactory.getDriver(),
                    result.getMethod().getMethodName());
            test.addScreenCaptureFromPath(path);
        } catch (Exception e) {
            test.warning("Screenshot capture failed: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentManager.getTest().skip("Test skipped: " + result.getThrowable());
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.getInstance().flush();
    }
}
