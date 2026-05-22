package auth;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * OAuth 2.0 Client Credentials grant.
 *
 * Flow:
 *   1. POST to /oauth/token with client_id, client_secret, grant_type=client_credentials
 *   2. Server returns { access_token, expires_in, token_type }
 *   3. Subsequent API calls send: Authorization: Bearer <access_token>
 *
 * Use case: service-to-service auth. NOT user login.
 *
 * Interview deep-dive (be ready):
 *   - Client Credentials → no user context, service identity only
 *   - Authorization Code → user logs in via browser, server gets code → exchanges for token
 *   - Password Grant → deprecated for security reasons (don't recommend in 2026)
 *   - Refresh Token → for renewing access tokens without re-login
 *
 * Token caching:
 *   In production you'd cache the token until expires_in - 30s buffer, then refresh.
 *   Shown here as a simple per-instance fetch. TokenManager handles caching properly.
 */
public class OAuth2ClientCredentialsAuth implements AuthStrategy {

    private static final Logger log = LogManager.getLogger(OAuth2ClientCredentialsAuth.class);

    private final String tokenUrl;
    private final String clientId;
    private final String clientSecret;
    private String accessToken;

    public OAuth2ClientCredentialsAuth(String tokenUrl, String clientId, String clientSecret) {
        this.tokenUrl = tokenUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    private String fetchToken() {
        log.info("Fetching OAuth2 token from {}", tokenUrl);
        Response response = RestAssured.given()
                .contentType("application/x-www-form-urlencoded")
                .formParam("grant_type", "client_credentials")
                .formParam("client_id", clientId)
                .formParam("client_secret", clientSecret)
                .post(tokenUrl);

        if (response.statusCode() != 200) {
            throw new RuntimeException("OAuth2 token fetch failed: " + response.statusCode()
                    + " | body=" + response.asString());
        }
        String token = response.jsonPath().getString("access_token");
        log.info("OAuth2 token acquired");
        return token;
    }

    @Override
    public RequestSpecification apply(RequestSpecification spec) {
        if (accessToken == null) {
            accessToken = fetchToken();
        }
        return spec.header("Authorization", "Bearer " + accessToken);
    }
}
