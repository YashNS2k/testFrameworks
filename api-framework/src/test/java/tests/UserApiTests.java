package tests;

import base.BaseTest;
import constants.HttpStatus;
import io.restassured.response.Response;
import models.request.CreateUserRequest;
import models.response.CreateUserResponse;
import models.response.SingleUserResponse;
import models.response.User;
import models.response.UserListResponse;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.JsonUtils;
import utils.SchemaValidator;

public class UserApiTests extends BaseTest {

    /**
     * GET single user — happy path.
     * Demonstrates: deserialization into nested POJO, field-level assertions.
     */
    @Test(groups = "smoke")
    public void getSingleUser_returnsExpectedUser() {
        Response response = userService.getById(2);

        Assert.assertEquals(response.statusCode(), HttpStatus.OK);

        SingleUserResponse body = JsonUtils.fromJson(response, SingleUserResponse.class);
        User user = body.getData();

        Assert.assertEquals(user.getId(), 2);
        Assert.assertNotNull(user.getEmail(), "Email should not be null");
        Assert.assertTrue(user.getEmail().contains("@"), "Email should be valid");
    }

    /**
     * GET single user — not found.
     * Demonstrates: negative test, status code assertion only (empty body).
     */
    @Test(groups = "regression")
    public void getSingleUser_returns404ForUnknown() {
        Response response = userService.getById(999);
        Assert.assertEquals(response.statusCode(), HttpStatus.NOT_FOUND);
    }

    /**
     * GET list with pagination.
     * Demonstrates: paginated response, list deserialization, math assertions.
     */
    @Test(groups = "regression")
    public void listUsers_paginationWorks() {
        Response response = userService.listUsers(2);

        Assert.assertEquals(response.statusCode(), HttpStatus.OK);

        UserListResponse list = JsonUtils.fromJson(response, UserListResponse.class);
        Assert.assertEquals(list.getPage(), 2);
        Assert.assertTrue(list.getData().size() <= list.getPerPage(),
                "Items per page should not exceed perPage limit");
        Assert.assertTrue(list.getTotalPages() >= list.getPage(),
                "Total pages should be >= current page");
    }

    /**
     * POST — create user.
     * Demonstrates: Builder pattern for request payload, response time SLA assertion.
     */
    @Test(groups = "smoke")
    public void createUser_returnsCreatedWithId() {
        CreateUserRequest payload = CreateUserRequest.builder()
                .name("Morpheus")
                .job("leader")
                .build();

        Response response = userService.createUser(payload);

        Assert.assertEquals(response.statusCode(), HttpStatus.CREATED);
        Assert.assertTrue(response.time() < 2000, "API should respond within 2s");

        CreateUserResponse body = JsonUtils.fromJson(response, CreateUserResponse.class);
        Assert.assertEquals(body.getName(), "Morpheus");
        Assert.assertEquals(body.getJob(), "leader");
        Assert.assertNotNull(body.getId());
        Assert.assertNotNull(body.getCreatedAt());
    }

    /**
     * PUT — full update.
     */
    @Test(groups = "regression")
    public void updateUser_returnsUpdatedFields() {
        CreateUserRequest payload = CreateUserRequest.builder()
                .name("Neo").job("the one").build();

        Response response = userService.updateUser(2, payload);

        Assert.assertEquals(response.statusCode(), HttpStatus.OK);
        CreateUserResponse body = JsonUtils.fromJson(response, CreateUserResponse.class);
        Assert.assertEquals(body.getName(), "Neo");
        Assert.assertEquals(body.getJob(), "the one");
    }

    /**
     * PATCH — partial update. Showing PUT vs PATCH semantic distinction.
     */
    @Test(groups = "regression")
    public void patchUser_returnsPartialUpdate() {
        CreateUserRequest payload = CreateUserRequest.builder()
                .job("architect").build();   // name omitted intentionally

        Response response = userService.patchUser(2, payload);
        Assert.assertEquals(response.statusCode(), HttpStatus.OK);
    }

    /**
     * DELETE — no content.
     */
    @Test(groups = "regression")
    public void deleteUser_returns204() {
        Response response = userService.deleteUser(2);
        Assert.assertEquals(response.statusCode(), HttpStatus.NO_CONTENT);
    }

    /**
     * Schema validation — proves response STRUCTURE, not just values.
     */
    @Test(groups = "contract")
    public void getSingleUser_matchesSchema() {
        Response response = userService.getById(2);
        SchemaValidator.validate(response, "schemas/single-user-schema.json");
    }
}
