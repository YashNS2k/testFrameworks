package auth;

import io.restassured.specification.RequestSpecification;

/**
 * Basic Authentication: username:password base64-encoded in the Authorization header.
 *
 * What interviewer will ask:
 *  "Is Basic Auth secure?" → Only over HTTPS. Base64 is encoding, not encryption.
 *  Anyone sniffing HTTP can decode it instantly.
 *
 * When to use: legacy systems, internal admin APIs. Avoid for public APIs.
 */
public class BasicAuth implements AuthStrategy {

    private final String username;
    private final String password;

    public BasicAuth(String username, String password) {
        this.username = username;
        this.password = password;
    }

    @Override
    public RequestSpecification apply(RequestSpecification spec) {
        return spec.auth().preemptive().basic(username, password);
    }
}
