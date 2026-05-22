package auth;

import io.restassured.specification.RequestSpecification;

/**
 * API Key auth. Can live in:
 *   - A header (most common): "X-API-Key: abc123"
 *   - A query param: "?api_key=abc123"
 *   - A cookie (rare)
 *
 * We support header + query because those are 99% of real-world usage.
 *
 * Interview talking point: API keys differ from Bearer tokens in that they
 * usually don't expire and are tied to a service/integration, not a user session.
 */
public class ApiKeyAuth implements AuthStrategy {

    public enum Location { HEADER, QUERY_PARAM }

    private final String keyName;
    private final String keyValue;
    private final Location location;

    public ApiKeyAuth(String keyName, String keyValue, Location location) {
        this.keyName = keyName;
        this.keyValue = keyValue;
        this.location = location;
    }

    @Override
    public RequestSpecification apply(RequestSpecification spec) {
        return switch (location) {
            case HEADER -> spec.header(keyName, keyValue);
            case QUERY_PARAM -> spec.queryParam(keyName, keyValue);
        };
    }
}
