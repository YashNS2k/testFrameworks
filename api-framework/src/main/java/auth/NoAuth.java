package auth;

import io.restassured.specification.RequestSpecification;

/**
 * No-op strategy for public endpoints. Better than passing null.
 * Null Object Pattern — eliminates null checks in the client.
 */
public class NoAuth implements AuthStrategy {
    @Override
    public RequestSpecification apply(RequestSpecification spec) {
        return spec;
    }
}
