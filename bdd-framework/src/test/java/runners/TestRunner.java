package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TestNG runner for Cucumber.
 *
 * features         → where the .feature files live
 * glue             → packages with @Given/@When/@Then steps AND hooks
 * tags             → which scenarios to run (also overridable via -Dcucumber.filter.tags)
 * plugin           → output formats. The 'tech.grasshopper' adapter generates ExtentReports
 *                    from Cucumber events automatically — no listener needed.
 *
 * AbstractTestNGCucumberTests gives us @DataProvider(parallel=true) for free.
 * Combined with testng.xml's parallel="methods", scenarios run in parallel
 * threads. Each thread gets its own driver via ThreadLocal.
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"stepdefinitions", "hooks"},
        plugin = {
                "pretty",
                "html:test-output/cucumber-html-report.html",
                "json:test-output/cucumber.json",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:",
                "rerun:test-output/failed-scenarios.txt"
        },
        monochrome = true,
        publish = false
)
public class TestRunner extends AbstractTestNGCucumberTests {

    /**
     * parallel=true enables scenario-level parallelism — each row from the
     * scenarios data provider runs on its own TestNG thread.
     */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
