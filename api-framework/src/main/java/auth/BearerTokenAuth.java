package auth;

import io.restassured.specification.RequestSpecification;

/**
 * Bearer Token authentication. Most common modern auth.
 *
 * Header: Authorization: Bearer <token>
 *
 * The token itself is usually:
 *   - A JWT (self-contained, signed, decodable)
 *   - An opaque token (random string, server-side lookup)
 *
 * Interview question: "How do you handle token expiry?"
 * Answer: TokenManager caches the token with TTL. On 401, invalidate and refetch.
 * For JWTs, decode the 'exp' claim and refresh BEFORE it expires.
 * (See TokenManager.java)
 */
public class BearerTokenAuth implements AuthStrategy {

    private final String token;

    public BearerTokenAuth(String token) {
        this.token = token;
    }

    @Override
    public RequestSpecification apply(RequestSpecification spec) {
        return spec.header("Authorization", "Bearer " + token);
    }
}
