package client;

import auth.AuthStrategy;
import constants.Endpoints;
import io.restassured.response.Response;
import models.request.CreateUserRequest;

import java.util.Map;

/**
 * SERVICE LAYER — one class per API resource.
 *
 * Why this layer exists:
 *   Tests should describe BUSINESS intent: userService.getById(1)
 *   Not HTTP intent: apiClient.get("/api/users/{id}", Map.of("id", 1))
 *
 * Same logic as Page Objects in UI tests. When the endpoint URL changes, you
 * update ONE method here. With raw RestAssured calls scattered in tests, you
 * grep-replace across 200 files.
 *
 * Interview question: "How is your test code organized?"
 * Right answer: "Test → Service → Client → RestAssured. Tests don't know URLs."
 */
public class UserService {

    private final ApiClient client;

    public UserService() {
        this.client = new ApiClient();
    }

    public UserService(AuthStrategy auth) {
        this.client = new ApiClient(auth);
    }

    public Response getById(int userId) {
        return client.get(Endpoints.USER_BY_ID, Map.of("id", userId));
    }

    public Response listUsers(int page) {
        return client.getWithQueryParams(Endpoints.USERS, Map.of("page", page));
    }

    public Response createUser(CreateUserRequest payload) {
        return client.post(Endpoints.USERS, payload);
    }

    public Response updateUser(int userId, CreateUserRequest payload) {
        return client.put(Endpoints.USER_BY_ID, Map.of("id", userId), payload);
    }

    public Response patchUser(int userId, CreateUserRequest payload) {
        return client.patch(Endpoints.USER_BY_ID, Map.of("id", userId), payload);
    }

    public Response deleteUser(int userId) {
        return client.delete(Endpoints.USER_BY_ID, Map.of("id", userId));
    }
}
