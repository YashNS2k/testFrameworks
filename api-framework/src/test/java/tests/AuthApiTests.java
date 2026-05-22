package tests;

import base.BaseTest;
import constants.HttpStatus;
import io.restassured.response.Response;
import models.request.LoginRequest;
import models.response.ErrorResponse;
import models.response.LoginResponse;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.JsonUtils;

public class AuthApiTests extends BaseTest {

    /**
     * Happy path login — get a token back.
     */
    @Test(groups = "smoke")
    public void login_withValidCredentials_returnsToken() {
        LoginRequest payload = LoginRequest.builder()
                .email("eve.holt@reqres.in")
                .password("cityslicka")
                .build();

        Response response = authService.login(payload);

        Assert.assertEquals(response.statusCode(), HttpStatus.OK);

        LoginResponse body = JsonUtils.fromJson(response, LoginResponse.class);
        Assert.assertNotNull(body.getToken());
        Assert.assertFalse(body.getToken().isEmpty());
    }

    /**
     * Negative: missing password.
     * Demonstrates ErrorResponse POJO deserialization for the failure case.
     */
    @Test(groups = "regression")
    public void login_withMissingPassword_returns400WithErrorMessage() {
        LoginRequest payload = LoginRequest.builder()
                .email("eve.holt@reqres.in")
                .build();   // password null — @JsonInclude(NON_NULL) drops it

        Response response = authService.login(payload);

        Assert.assertEquals(response.statusCode(), HttpStatus.BAD_REQUEST);
        ErrorResponse error = JsonUtils.fromJson(response, ErrorResponse.class);
        Assert.assertTrue(error.getError().toLowerCase().contains("password"));
    }

    /**
     * CHAINED test pattern — register a user, then immediately use the token.
     *
     * Interview talking point: most API tests need a chain (login → create → verify).
     * Best practice: NEVER hardcode tokens. Always fetch in @BeforeMethod or chain
     * within the test if the test owns the lifecycle.
     */
    @Test(groups = "regression")
    public void register_thenUseToken_succeeds() {
        // Step 1: register and get token
        LoginRequest payload = LoginRequest.builder()
                .email("eve.holt@reqres.in")
                .password("pistol")
                .build();
        Response registerResponse = authService.register(payload);
        Assert.assertEquals(registerResponse.statusCode(), HttpStatus.OK);

        String token = JsonUtils.fromJson(registerResponse, LoginResponse.class).getToken();
        Assert.assertNotNull(token);

        // Step 2: in a real app, you'd now use the token for an authenticated call:
        //   UserService secureService = new UserService(new BearerTokenAuth(token));
        //   secureService.getById(2);
        //
        // ReqRes is public so we don't actually need it — but the pattern is
        // exactly this.
    }
}
