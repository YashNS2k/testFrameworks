package auth;

import io.restassured.specification.RequestSpecification;

/**
 * Strategy Pattern for authentication.
 *
 * Different APIs use different auth mechanisms. Instead of if/else in every
 * test, each auth type is a strategy class. The client picks one and applies
 * it to the request spec.
 *
 * Interview talking point: "How would you support multiple auth types?"
 *   → Strategy pattern. New auth = new class implementing this interface.
 *   No changes to existing code. Open/Closed principle.
 */
public interface AuthStrategy {
    RequestSpecification apply(RequestSpecification spec);
}
