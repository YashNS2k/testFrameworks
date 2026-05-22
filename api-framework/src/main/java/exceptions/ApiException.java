package exceptions;

/**
 * Domain-specific exception for API failures. Tests can catch this instead
 * of generic RuntimeException.
 */
public class ApiException extends RuntimeException {

    private final int statusCode;

    public ApiException(int statusCode, String message) {
        super("API call failed [status=" + statusCode + "]: " + message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() { return statusCode; }
}
