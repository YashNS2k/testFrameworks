# Selenium Framework — Interview Reference

Java + Maven + TestNG + Selenium 4 + ExtentReports + Jenkins. Demo site: saucedemo.com.

---

## Run

```bash
# Default
mvn clean test

# With overrides
mvn clean test -Dbrowser=FIREFOX -Denv=qa -Dheadless=true
```

Outputs: `test-output/ExtentReport.html`, `test-output/screenshots/`, `test-output/logs/`.

---

## Project structure (and why each piece exists)

```
src/main/java/
├── base/BaseTest.java          → @BeforeMethod / @AfterMethod driver lifecycle
├── driver/
│   ├── DriverManager.java      → Factory pattern: chrome/firefox/edge
│   └── DriverFactory.java      → ThreadLocal<WebDriver> for parallel
├── pages/                      → Page Object Model
│   ├── BasePage.java           → Shared click/type/getText (waits built-in)
│   ├── LoginPage.java
│   ├── InventoryPage.java
│   ├── CartPage.java
│   └── CheckoutPage.java
├── utils/
│   ├── ConfigReader.java       → Singleton properties loader
│   ├── ExcelUtils.java         → Apache POI data-driven
│   ├── ExtentManager.java      → Thread-safe reporter
│   ├── ScreenshotUtils.java    → On-failure capture
│   └── WaitUtils.java          → Explicit wait wrappers
├── listeners/
│   ├── TestListener.java       → ITestListener (report + screenshot)
│   ├── RetryAnalyzer.java      → IRetryAnalyzer
│   └── AnnotationTransformer.java → Apply retry globally
└── enums/BrowserType.java

src/test/java/
├── tests/                      → LoginTest, CheckoutTest
└── dataproviders/TestDataProvider.java

src/test/resources/
├── config.properties
├── config-qa.properties        → -Denv=qa picks this
├── testdata.xlsx               → Used by @DataProvider (create manually)
└── log4j2.xml

testng.xml                      → parallel="methods" thread-count=3
Jenkinsfile                     → CI/CD with parameterized build
pom.xml
```

---

## Interview cheat sheet — the 12 questions you WILL be asked

### 1. "What design patterns did you use?"
- **Page Object Model** — one class per page, business methods only
- **Factory** — `DriverManager.createDriver()` returns the right WebDriver subclass
- **Singleton** — `ConfigReader`, `ExtentManager` (one instance per JVM)
- **Builder/Fluent** — pages return next page: `loginAs(...).addItemToCart(...)`

### 2. "How do you run tests in parallel?"
Two ingredients:
1. `testng.xml` → `parallel="methods" thread-count="3"`
2. `DriverFactory` uses `ThreadLocal<WebDriver>` so each thread has its own driver
Without ThreadLocal, parallel threads share one driver and break each other.

### 3. "Implicit vs explicit vs fluent wait?"
- **Implicit**: set once on driver, applies to every `findElement`. Don't use — hides timing bugs.
- **Explicit**: `WebDriverWait` + `ExpectedConditions` — wait for SPECIFIC condition (visibility, clickable). Use this.
- **Fluent**: explicit + polling interval + ignored exceptions list.
- **Never mix implicit + explicit** — total timeout becomes unpredictable.

### 4. "How do you handle screenshots on failure?"
In `TestListener.onTestFailure`: cast driver to `TakesScreenshot`, save the PNG, then `ExtentTest.addScreenCaptureFromPath()`. Runs BEFORE `@AfterMethod`, so the driver is still alive.

### 5. "How do you achieve data-driven testing?"
`@DataProvider` annotation on a method returning `Object[][]`. The data source is `ExcelUtils.readSheet()` using Apache POI's XSSFWorkbook (for .xlsx). Use `DataFormatter` to handle numeric vs string cells uniformly.

### 6. "How is your retry logic configured?"
`RetryAnalyzer implements IRetryAnalyzer` returns true while count < MAX. Applied globally via `AnnotationTransformer implements IAnnotationTransformer` registered as a listener in `testng.xml`. Caveat to mention: retries can mask real flakiness; usually limit to 1 and log it.

### 7. "How do you handle different environments (dev/qa/prod)?"
`-Denv=qa` from CLI. `ConfigReader` static block reads `config-${env}.properties`. CLI system properties override file values via `System.getProperty()`.

### 8. "Why ThreadLocal and not just a static WebDriver?"
A static WebDriver is shared across threads. In parallel mode, thread A's `driver.get(url1)` and thread B's `driver.click(button2)` race on the same browser. ThreadLocal gives each thread its own instance. `remove()` in quitDriver prevents memory leak because TestNG reuses threads from a pool.

### 9. "How does your CI/CD work?"
Jenkinsfile defines a declarative pipeline:
- Parameterized: choose browser, env, suite at build time
- Stages: Checkout → Build → Test
- Post: `junit` archives TestNG XML, `publishHTML` exposes Extent report, `archiveArtifacts` keeps screenshots, `emailext` sends failure email
- Nightly cron trigger for regression
- Headless mode (`-Dheadless=true`) — no display needed on CI agent

### 10. "What's StaleElementReferenceException? How do you fix it?"
Element was found, then DOM re-rendered (React/Angular re-mount), making the reference stale. Fix: re-find the element. In our framework, `BasePage` methods always call `WaitUtils.waitForVisibility` which re-locates — so transient staleness is absorbed. For persistent cases, wrap in try/catch and retry, or use `ExpectedConditions.refreshed(...)`.

### 11. "How do you locate elements? Priority?"
1. `id` (fastest, unique)
2. `name`
3. CSS selectors (faster than XPath; can't traverse up)
4. XPath (slowest but most flexible — only when needed for text or parent traversal)
Avoid: absolute XPath (`/html/body/div[2]/...`), class names that are too generic, `linkText` (breaks on copy edits).

### 12. "Walk me through a test execution flow"
1. Maven Surefire reads `pom.xml`, picks up `testng.xml`
2. TestNG loads listeners (`TestListener`, `AnnotationTransformer`)
3. For each `@Test`: `AnnotationTransformer` attaches `RetryAnalyzer`
4. `@BeforeMethod` (in `BaseTest`) → `DriverFactory.initDriver()` puts WebDriver in ThreadLocal
5. `TestListener.onTestStart` → `ExtentManager.createTest(...)`
6. Test runs → uses Page Objects → assertions
7. If failure → `onTestFailure` captures screenshot, attaches to Extent
8. `@AfterMethod` → `DriverFactory.quitDriver()` (driver.quit + ThreadLocal.remove)
9. `onFinish` → `extent.flush()` writes HTML report

---

## Likely follow-up traps

- **"Why not use page factory `@FindBy`?"** Page Factory's lazy initialization is risky with SPAs (elements re-render and `@FindBy` references go stale). Plain `By` + explicit wait is more robust. Selenium team has stopped enhancing PageFactory.
- **"What about Selenium Grid?"** Mention Selenium 4 Grid (dynamic, fully distributed) or cloud (BrowserStack/Sauce/LambdaTest). Driver creation would happen via `RemoteWebDriver` against the hub URL — small change in `DriverManager`.
- **"How do you handle authentication tokens?"** Either inject cookies via `driver.manage().addCookie()` after a one-time API login, or hit a `/login-as` test endpoint. UI-login-per-test is the slowest possible approach.
- **"How would you scale to 500 tests?"** Group tagging (`smoke`, `regression`), parallel execution, headless on Grid, API setup for state (don't UI-test prerequisites), retry only flaky ones.

---

## Note on the testdata.xlsx file
You need to create this manually. Sheet name `Login`, columns: username | password | expectedResult. Example rows:
- `standard_user | secret_sauce | success`
- `locked_out_user | secret_sauce | failure`
- `problem_user | secret_sauce | success`
