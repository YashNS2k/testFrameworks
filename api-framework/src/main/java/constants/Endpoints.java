package constants;

/**
 * Centralized endpoint paths. NEVER hardcode URL strings in tests.
 *
 * Why a class of constants and not properties file?
 *   Compile-time checking. If you rename USERS_BY_ID and forget to update a
 *   test, the build breaks immediately. With properties files, you find out
 *   at runtime. Properties belong to ENVIRONMENT config (baseUrl, timeouts),
 *   not endpoint paths.
 */
public final class Endpoints {

    private Endpoints() {}

    // User endpoints
    public static final String USERS = "/api/users";
    public static final String USER_BY_ID = "/api/users/{id}";

    // Auth endpoints
    public static final String LOGIN = "/api/login";
    public static final String REGISTER = "/api/register";

    // Resource endpoints
    public static final String UNKNOWN_RESOURCES = "/api/unknown";
    public static final String UNKNOWN_BY_ID = "/api/unknown/{id}";
}
