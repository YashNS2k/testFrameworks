package client;

import auth.AuthStrategy;
import auth.NoAuth;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * Thin generic HTTP client. Tests rarely call this directly — they go through
 * service classes (UserService, AuthService) that encapsulate endpoints +
 * request building.
 *
 * Returns raw Response. Deserialization is the caller's job — they know what
 * POJO they expect.
 *
 * Layering:
 *   Test → UserService → ApiClient → RestAssured
 *
 * Why layered? When the API team changes /api/users to /v2/users, only
 * UserService changes. 200 tests don't.
 */
public class ApiClient {

    private static final Logger log = LogManager.getLogger(ApiClient.class);
    private final AuthStrategy auth;

    public ApiClient() {
        this(new NoAuth());
    }

    public ApiClient(AuthStrategy auth) {
        this.auth = auth;
    }

    private RequestSpecification spec() {
        return RequestSpecFactory.baseSpec(auth);
    }

    public Response get(String endpoint) {
        log.info("GET {}", endpoint);
        return spec().when().get(endpoint).then().extract().response();
    }

    public Response get(String endpoint, Map<String, ?> pathParams) {
        log.info("GET {} | params={}", endpoint, pathParams);
        return spec().pathParams(pathParams).when().get(endpoint)
                .then().extract().response();
    }

    public Response getWithQueryParams(String endpoint, Map<String, ?> queryParams) {
        log.info("GET {} | query={}", endpoint, queryParams);
        return spec().queryParams(queryParams).when().get(endpoint)
                .then().extract().response();
    }

    public Response post(String endpoint, Object body) {
        log.info("POST {}", endpoint);
        return spec().body(body).when().post(endpoint)
                .then().extract().response();
    }

    public Response put(String endpoint, Map<String, ?> pathParams, Object body) {
        log.info("PUT {} | params={}", endpoint, pathParams);
        return spec().pathParams(pathParams).body(body).when().put(endpoint)
                .then().extract().response();
    }

    public Response patch(String endpoint, Map<String, ?> pathParams, Object body) {
        log.info("PATCH {} | params={}", endpoint, pathParams);
        return spec().pathParams(pathParams).body(body).when().patch(endpoint)
                .then().extract().response();
    }

    public Response delete(String endpoint, Map<String, ?> pathParams) {
        log.info("DELETE {} | params={}", endpoint, pathParams);
        return spec().pathParams(pathParams).when().delete(endpoint)
                .then().extract().response();
    }
}
