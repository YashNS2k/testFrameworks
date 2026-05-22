package base;

import client.AuthService;
import client.UserService;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.testng.annotations.BeforeSuite;

/**
 * Test base class. Sets global RestAssured config ONCE per suite.
 *
 * Why @BeforeSuite and not @BeforeClass?
 *   These settings are JVM-global. Setting them per class wastes time and risks
 *   race conditions if parallel suites mutate the config.
 *
 * Service instances are protected — subclasses can use them directly.
 */
public abstract class BaseTest {

    protected final UserService userService = new UserService();
    protected final AuthService authService = new AuthService();

    @BeforeSuite(alwaysRun = true)
    public void globalSetUp() {
        // Allow self-signed certs in non-prod environments
        RestAssured.config = RestAssuredConfig.config()
                .sslConfig(SSLConfig.sslConfig().relaxedHTTPSValidation());

        // Don't follow redirects automatically — tests should assert 3xx responses
        RestAssured.config = RestAssured.config().redirect(
                RestAssured.config().getRedirectConfig().followRedirects(false));
    }
}
