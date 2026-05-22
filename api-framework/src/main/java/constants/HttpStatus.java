package constants;

/**
 * Named HTTP status codes — readability over magic numbers in tests.
 * `assertEquals(response.getStatusCode(), HttpStatus.OK)` reads better than
 * `assertEquals(response.getStatusCode(), 200)`.
 */
public final class HttpStatus {

    private HttpStatus() {}

    public static final int OK = 200;
    public static final int CREATED = 201;
    public static final int NO_CONTENT = 204;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int CONFLICT = 409;
    public static final int UNPROCESSABLE_ENTITY = 422;
    public static final int INTERNAL_SERVER_ERROR = 500;
    public static final int SERVICE_UNAVAILABLE = 503;
}
