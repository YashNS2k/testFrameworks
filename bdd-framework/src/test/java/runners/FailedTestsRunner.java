package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * SMART RETRY — explicit, not magic.
 *
 * Cucumber's main runner writes a 'rerun:' file containing only the failed
 * scenarios from the last run. This runner reads that file and re-executes
 * ONLY those scenarios.
 *
 * Why this beats a global TestNG IRetryAnalyzer:
 *   1. Failures are visible — you SEE the failed-scenarios.txt file after run 1.
 *   2. Retries are a deliberate second job, not a hidden retry-3-times mask.
 *   3. The flaky-tests.csv tracker (RetryTracker.java) records what was retried
 *      so the team can triage flaky tests instead of letting them rot.
 *   4. Works at SCENARIO level, not method level — correct granularity for BDD.
 *
 * Typical pipeline:
 *   stage('Test')        → mvn test -Dcucumber.options="--glue ... --tags @smoke"
 *   stage('Retry Failed')→ mvn test -Dsuite.xml=testng-rerun.xml   (uses this runner)
 *
 * If the rerun file is empty (no failures), this class executes zero tests.
 */
@CucumberOptions(
        features = "@test-output/failed-scenarios.txt",   // notice the @ — means "read from this file"
        glue = {"stepdefinitions", "hooks"},
        plugin = {
                "pretty",
                "html:test-output/cucumber-rerun-report.html",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        },
        monochrome = true
)
public class FailedTestsRunner extends AbstractTestNGCucumberTests {
}
