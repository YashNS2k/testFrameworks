# BDD Selenium Framework — Interview Reference

Java 17 + Maven + Cucumber 7 + TestNG + Selenium 4 + ExtentReports + Log4j2 + RestAssured + Jenkins.

Demo site: saucedemo.com.

---

## Run

```bash
# Default — runs @smoke tagged scenarios locally
mvn clean test

# Filter by tag
mvn clean test -Dcucumber.filter.tags="@regression"

# Run on Grid
mvn clean test -Dremote=true -DhubUrl=http://localhost:4444/wd/hub

# Run on BrowserStack
mvn clean test -Dremote=true \
  -DhubUrl=https://USER:KEY@hub-cloud.browserstack.com/wd/hub

# Re-run only failed scenarios from previous run
mvn test -Dsuite.xml=testng-rerun.xml
```

Outputs: `test-output/Spark.html` (Extent), `test-output/cucumber-html-report.html`, `test-output/screenshots/`, `test-output/logs/`, `test-output/flaky-tests.csv`.

---

## The four improvements over the previous framework

### 1. BDD with Cucumber
- `.feature` files in Gherkin → readable by non-devs
- Step definitions in `stepdefinitions/` package — glue between Gherkin and Page Objects
- `Hooks.java` replaces TestNG's `@BeforeMethod`/`@AfterMethod` for lifecycle
- `AbstractTestNGCucumberTests` lets us run under TestNG (keeps parallel + reporting)
- `extentreports-cucumber7-adapter` auto-generates Extent reports from Cucumber events

### 2. API auth layer (skip UI login)
- `ApiClient.java` — RestAssured-based, hits the backend auth endpoint
- `AuthHelper.java` — calls ApiClient, injects the resulting cookie/token into the driver
- Triggered by tagging a scenario with `@api-login` — `Hooks.java` runs the API login before that scenario
- Tests where login IS the thing under test (`login.feature`) still use UI login
- **Honest caveat:** saucedemo has no real public API — for the demo we inject the `session-username` cookie that saucedemo's frontend uses. Real-world swap: replace ApiClient.login() with your actual auth endpoint. Nothing else changes.

### 3. Selenium Grid / cloud support
- `DriverManager.createDriver(browser, headless, remote)` — when `remote=true`, returns a `RemoteWebDriver` pointing at `hubUrl`
- Same code path for local dev, Selenium 4 Grid, BrowserStack, Sauce Labs, LambdaTest
- CLI: `-Dremote=true -DhubUrl=<hub_url>`
- Jenkins parameter `USE_GRID` controls this per build

### 4. Smart retry (instrumented, not blind)
Three pieces working together:
- **`RetryTracker.java`** — records every retry to `flaky-tests.csv` with attempts, recovery status, last failure reason
- **`FailedTestsRunner.java`** — second runner that reads Cucumber's `rerun:` file and re-executes only failed scenarios
- **Jenkins stage "Retry Failed Scenarios"** — conditionally runs the rerun suite, marks the build `unstable` (not green) if anything had to be retried
- Result: tests that pass on first try → green build. Tests that pass on retry → unstable + flaky email. Tests that fail on retry → red build. No more "passed on attempt 3" being treated as a pass.

---

## Project structure

```
src/main/java/
├── api/
│   ├── ApiClient.java          → RestAssured wrapper for backend calls
│   └── AuthHelper.java         → API login → cookie injection
├── base/                       → (kept folder for future shared classes)
├── driver/
│   ├── DriverManager.java      → Factory: local OR remote (Grid)
│   └── DriverFactory.java      → ThreadLocal<WebDriver>
├── enums/BrowserType.java
├── hooks/Hooks.java            → @Before / @After / @AfterAll
├── pages/                      → POM: BasePage, LoginPage, InventoryPage, CartPage, CheckoutPage
├── listeners/                  → (empty — TestNG listeners replaced by Cucumber hooks)
└── utils/
    ├── ConfigReader.java       → Singleton properties
    ├── LoggerUtil.java         → Log4j wrapper
    ├── WaitUtils.java          → Explicit wait helpers
    ├── ScreenshotUtils.java    → File + bytes
    └── RetryTracker.java       → Flaky-test telemetry

src/test/java/
├── runners/
│   ├── TestRunner.java         → Main Cucumber runner
│   └── FailedTestsRunner.java  → Reads rerun file, re-executes failed only
└── stepdefinitions/
    ├── LoginSteps.java
    └── CheckoutSteps.java

src/test/resources/
├── features/                   → login.feature, checkout.feature
├── config/                     → config.properties, config-qa.properties
├── extent.properties           → ExtentCucumberAdapter config
└── log4j2.xml                  → Console + rolling file + flaky-only appender

testng.xml                      → Main suite
testng-rerun.xml                → Rerun-failed suite
Jenkinsfile                     → 3 stages: Build, Test, Retry-Failed
pom.xml
```

---

## Interview cheat sheet — what you WILL be asked

### 1. "Why BDD / Cucumber over plain TestNG?"
BDD's value isn't technical, it's communication. Gherkin scenarios are reviewable by product managers, BAs, and manual QAs. The trade-off: step definitions add a layer of indirection — for purely technical tests with no non-dev stakeholders, BDD is overhead. Use it where the audience is mixed.

### 2. "Walk me through a scenario execution"
1. Maven Surefire runs `testng.xml` → invokes `TestRunner` (extends `AbstractTestNGCucumberTests`)
2. `@DataProvider(parallel=true)` returns scenarios — each goes to its own thread
3. For each scenario: `@Before(order=0)` initializes driver
4. If scenario tagged `@api-login`, `@Before(order=10)` runs API login + cookie injection
5. Steps execute → call Page Object methods → assertions
6. `@After(order=10)` captures screenshot on failure, updates RetryTracker
7. `@After(order=0)` quits driver
8. `@AfterAll` flushes `flaky-tests.csv`
9. Cucumber writes `failed-scenarios.txt` for the rerun stage

### 3. "How does parallel execution work in your setup?"
Three layers:
- `testng.xml`: `parallel="methods" thread-count="3"`
- `TestRunner.scenarios()`: `@DataProvider(parallel=true)` (overriding the parent)
- `DriverFactory`: `ThreadLocal<WebDriver>` so each thread has its own driver
Without ANY of these three, parallelism breaks.

### 4. "How do you bypass UI login? Why?"
Two reasons to bypass:
- **Speed**: UI login is ~3s/test. With 200 tests, that's 10 minutes wasted just on login.
- **Failure isolation**: when login is flaky, every test fails for the wrong reason. Bypassing it via API means only the actual login tests catch login bugs.

Mechanism: `@api-login` tag → `Hooks.apiLoginShortcut()` → `AuthHelper.loginViaApi()` → in real apps, calls `ApiClient.login()` then `driver.manage().addCookie()` with the token. In our saucedemo example we inject the `session-username` cookie directly because saucedemo has no real API.

### 5. "How would you run on Selenium Grid?"
`-Dremote=true -DhubUrl=http://hub:4444/wd/hub`. `DriverManager.createRemoteDriver()` wraps the same browser capabilities in a `RemoteWebDriver`. For cloud (BrowserStack/Sauce), hubUrl includes credentials and you add cloud-specific caps (build name, OS, etc) via `MutableCapabilities.setCapability()`.

### 6. "How do you handle flaky tests?"
"We don't retry blindly. Three things:
- Failed scenarios get logged to `flaky-tests.csv` via `RetryTracker`
- Cucumber writes `failed-scenarios.txt` after run 1 — only those re-run in stage 2
- If retry succeeds, Jenkins marks build `unstable` (not green) and sends a flaky-tests email
- We triage the top 5 flaky tests every sprint and fix the root cause"

This is the answer that separates senior candidates from junior ones. "We retry 3 times" is the junior answer.

### 7. "How is logging structured?"
Log4j2 with three concerns:
- **Console** — for dev viewing
- **Rolling file** (`automation.log`, max 10MB, 5 archives) — for CI artifacts
- **Flaky-only file** (`flaky.log`) — `RetryTracker`'s WARN logs go here ALSO; lets you grep retry events without noise
- Selenium's internal loggers set to `WARN` to mute the chatter

### 8. "How do hooks differ from TestNG annotations?"
Cucumber's `@Before`/`@After` replace TestNG's `@BeforeMethod`/`@AfterMethod` for scenario-level setup. Key differences:
- **Tagged hooks**: `@Before("@api-login")` runs only for scenarios with that tag — TestNG has no clean equivalent
- **Order**: `@Before(order=0)` runs first, `@Before(order=10)` runs after. Reversed for `@After`.
- **Access to Scenario object**: lets you check `scenario.isFailed()`, attach screenshots, read tags
- We still keep TestNG underneath for parallelism + Surefire integration — best of both

### 9. "Why ExtentCucumberAdapter and not a custom listener?"
The adapter consumes Cucumber events directly and writes Extent reports automatically — no need to wire `ITestListener.onTestStart/Success/Failure`. Saves ~80 lines of boilerplate. Configured via `extent.properties`.

### 10. "What if Cucumber's rerun file is empty?"
`FailedTestsRunner` with `features = "@test-output/failed-scenarios.txt"` finds zero scenarios → exits successfully with 0 tests run. The Jenkins stage guards this with `when { expression { fileExists(...) } }` to skip the stage entirely.

### 11. "Three things you'd improve next"
Be ready with honest weak points:
- **Test data management**: currently hardcoded in feature files. Better: external JSON/Excel + faker for unique data per run
- **Visual regression**: no screenshot diffing. Tools: Applitools, Percy
- **Reporting dashboard**: results in HTML, not historical. Better: push to Allure TestOps, ReportPortal, or a custom DB for trend graphs

### 12. "How would you scale this to 1000 tests?"
- Aggressive tagging — most CI runs hit `@smoke` (50 tests) only
- API setup everywhere it's not the SUT
- Grid with N nodes — TestNG thread count × node count = effective parallelism
- Shard by feature in CI (3 parallel Jenkins jobs by directory)
- Mocked third-party services (Wiremock) to remove network flakiness

---

## What's HONESTLY missing (don't bluff in interviews)

- **No real API auth** for saucedemo — the cookie injection IS the demo. Say "in our real project the API endpoint is `POST /auth/login`" rather than claiming saucedemo has one.
- **No Grid actually running** — the code SUPPORTS Grid but you need to `docker run` the hub yourself. The setup command for the interviewer: `docker run -d -p 4444:4444 selenium/standalone-chrome:latest`
- **Feature files don't cover edge cases** — only 5 scenarios. Real product would have 50+.
- **No CI secrets management** — credentials in plain properties files for demo. Production = Jenkins credentials store, Vault, or env variables.

If asked about any of these, say "this is a learning framework; in production I'd…" rather than pretending it's done.
