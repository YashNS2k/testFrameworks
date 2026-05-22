package api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.logging.log4j.Logger;
import utils.ConfigReader;
import utils.LoggerUtil;

import static io.restassured.RestAssured.given;

/**
 * API client for backend operations that bypass the UI.
 *
 * WHY THIS EXISTS — the interview answer:
 *   "Logging in through the UI in every test is a tax. A 200-test suite where
 *    each test does UI login burns ~3 seconds × 200 = 10 minutes on login alone.
 *    The fix: log in ONCE via the backend API, capture the session token / cookie,
 *    and inject it into the browser. UI login then runs only in the @login-test
 *    feature where it IS the thing under test."
 *
 * HONEST NOTE on saucedemo:
 *   saucedemo.com does NOT expose a real login API. The site is a frontend-only
 *   demo. In a real product the call would be:
 *      POST /api/auth/login  { username, password }   → returns token / session cookie
 *
 *   For demo purposes this class shows the SHAPE of an API auth call. In the
 *   AuthHelper class we use saucedemo's known session-cookie format directly,
 *   which simulates the same outcome (skip the UI login).
 *
 *   For YOUR real project at work — replace login() with the actual auth endpoint.
 *   Nothing else in the framework changes.
 */
public class ApiClient {

    private static final Logger log = LoggerUtil.getLogger(ApiClient.class);

    static {
        RestAssured.baseURI = ConfigReader.get("apiBaseUrl", "https://www.saucedemo.com");
    }

    /**
     * Real-world template — replace endpoint + payload for your actual app.
     * Returns the auth token from the response.
     */
    public static String login(String username, String password) {
        log.info("API login | user={}", username);

        Response response = given()
                .contentType("application/json")
                .body(String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password))
                .when()
                .post("/api/auth/login")    // ← replace with your real endpoint
                .then()
                .extract().response();

        if (response.statusCode() != 200) {
            throw new RuntimeException("API login failed | status=" + response.statusCode()
                    + " | body=" + response.asString());
        }

        String token = response.jsonPath().getString("token");
        log.info("API login succeeded | token={}***", token != null ? token.substring(0, 4) : "null");
        return token;
    }

    /**
     * Generic helper for seeding test state via API (create user, add to cart server-side, etc).
     * Example: cartSeed = ApiClient.post("/api/cart", "{\"itemId\":1}", token);
     */
    public static Response post(String endpoint, String body, String authToken) {
        log.info("API POST {} ", endpoint);
        return given()
                .header("Authorization", "Bearer " + authToken)
                .contentType("application/json")
                .body(body)
                .when()
                .post(endpoint);
    }
}
