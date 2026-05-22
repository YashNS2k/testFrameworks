package client;

import auth.AuthStrategy;
import auth.NoAuth;
import config.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Builds the request spec with sensible defaults + auth strategy.
 *
 * Why a builder/factory and not RestAssured.given() inline?
 *   Every test would re-set base URL, content type, logging, auth. DRY violation.
 *   This produces a pre-configured spec; tests just call .when().get(endpoint).
 *
 * RequestLoggingFilter / ResponseLoggingFilter:
 *   Logs every request/response. Critical for debugging CI failures where you
 *   can't attach a debugger. Verbosity controlled via -DapiLogging=ALL|HEADERS|NONE
 */
public class RequestSpecFactory {

    public static RequestSpecification baseSpec() {
        return baseSpec(new NoAuth());
    }

    public static RequestSpecification baseSpec(AuthStrategy auth) {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("baseUrl"))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter());

        // ReqRes-specific: x-api-key required on every call.
        // For your real project, this might be a different header — or removed entirely
        // if all auth goes through the AuthStrategy.
        String apiKey = ConfigReader.get("apiKey", "");
        if (!apiKey.isEmpty()) {
            builder.addHeader("x-api-key", apiKey);
        }

        RequestSpecification spec = builder.build();
        return auth.apply(spec);
    }
}
