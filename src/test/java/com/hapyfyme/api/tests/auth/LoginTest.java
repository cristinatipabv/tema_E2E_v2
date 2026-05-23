package com.hapyfyme.api.tests.auth;

import com.hapifyme.api.base.BaseTest;
import com.hapifyme.api.constants.Endpoints;
import com.hapifyme.api.models.request.LoginRequest;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class LoginTest extends BaseTest {

    @Test
    public void loginSuccessfully() {

        LoginRequest request =
                new LoginRequest(
                        "test@mail.com",
                        "Password123!"
                );

        Response response =
                given()
                        .contentType(ContentType.JSON)
                        .body(request)
                        .when()
                        .post(Endpoints.LOGIN);

        response.then()
                .statusCode(200);

        String token =
                response.jsonPath()
                        .getString("token");

        Assert.assertNotNull(token);
    }
}