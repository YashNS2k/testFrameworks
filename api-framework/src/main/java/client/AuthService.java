package client;

import constants.Endpoints;
import io.restassured.response.Response;
import models.request.LoginRequest;

public class AuthService {

    private final ApiClient client = new ApiClient();

    public Response login(LoginRequest request) {
        return client.post(Endpoints.LOGIN, request);
    }

    public Response register(LoginRequest request) {
        return client.post(Endpoints.REGISTER, request);
    }
}
