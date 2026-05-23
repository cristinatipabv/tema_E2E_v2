package com.hapyfyme.api.tests.user;

import com.hapifyme.api.models.request.LoginRequest;
import com.hapifyme.api.models.request.RegisterRequest;
import com.hapifyme.api.utils.ApiPoller;
import com.hapifyme.api.utils.DataGenerator;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import org.testng.annotations.Test;
import org.testng.Assert;
import static io.restassured.RestAssured.given;


public class UserLifecycleTest {

    private final String BASE_URL =
            "https://your-api-url.com";

    @Test
    public void completeUserLifecycleTest() {

        /*
         * STEP 1 - REGISTER
         */

        String email =
                DataGenerator.generateRandomEmail();

        String name =
                DataGenerator.generateRandomName();

        String password = "Password123!";

        RegisterRequest registerRequest =
                new RegisterRequest(
                        name,
                        email,
                        password
                );

        Response registerResponse =
                given()
                        .contentType(ContentType.JSON)
                        .body(registerRequest)
                        .when()
                        .post(BASE_URL + "/user/register.php");

        registerResponse.then()
                .statusCode(201);

        String apiKey =
                registerResponse.jsonPath()
                        .getString("api_key");

        Integer userId =
                registerResponse.jsonPath()
                        .getInt("user_id");

        Assert.assertNotNull(apiKey);
        Assert.assertNotNull(userId);

        /*
         * STEP 2 - WAIT FOR TOKEN
         */

        String confirmationToken =
                ApiPoller.waitForConfirmationToken(
                        BASE_URL,
                        apiKey,
                        userId
                );

        Assert.assertNotNull(confirmationToken);

        /*
         * STEP 3 - CONFIRM EMAIL
         */

        Response confirmResponse =
                given()
                        .queryParam(
                                "token",
                                confirmationToken
                        )
                        .when()
                        .get(BASE_URL
                                + "/user/confirm_email.php");

        confirmResponse.then()
                .statusCode(200);

        /*
         * STEP 4 - LOGIN
         */

        LoginRequest loginRequest =
                new LoginRequest(
                        email,
                        password
                );

        Response loginResponse =
                given()
                        .contentType(ContentType.JSON)
                        .body(loginRequest)
                        .when()
                        .post(BASE_URL + "/user/login.php");

        loginResponse.then()
                .statusCode(200);

        String bearerToken =
                loginResponse.jsonPath()
                        .getString("token");

        Assert.assertNotNull(bearerToken);

        /*
         * STEP 5 - GET PROFILE
         */

        Response profileResponse =
                given()
                        .header(
                                "x-api-key",
                                apiKey
                        )
                        .when()
                        .get(BASE_URL
                                + "/user/get_profile.php");

        profileResponse.then()
                .statusCode(200);

        String returnedEmail =
                profileResponse.jsonPath()
                        .getString("email");

        String returnedName =
                profileResponse.jsonPath()
                        .getString("name");

        Assert.assertEquals(
                returnedEmail,
                email
        );

        Assert.assertEquals(
                returnedName,
                name
        );

        /*
         * STEP 6 - UPDATE PROFILE
         */

        String updatedName = "UpdatedName";

        Response updateResponse =
                given()
                        .contentType(ContentType.JSON)
                        .header(
                                "Authorization",
                                "Bearer " + bearerToken
                        )
                        .body("""
                                {
                                    "name": "%s"
                                }
                                """.formatted(updatedName))
                        .when()
                        .put(BASE_URL
                                + "/user/update_profile.php");

        updateResponse.then()
                .statusCode(200);

        /*
         * STEP 7 - VALIDATE UPDATED PROFILE
         */

        Response updatedProfileResponse =
                given()
                        .header(
                                "x-api-key",
                                apiKey
                        )
                        .when()
                        .get(BASE_URL
                                + "/user/get_profile.php");

        updatedProfileResponse.then()
                .statusCode(200);

        String actualUpdatedName =
                updatedProfileResponse.jsonPath()
                        .getString("name");

        Assert.assertEquals(
                actualUpdatedName,
                updatedName
        );

        /*
         * STEP 8 - DELETE PROFILE
         */

        Response deleteResponse =
                given()
                        .header(
                                "Authorization",
                                "Bearer " + bearerToken
                        )
                        .when()
                        .delete(BASE_URL
                                + "/user/delete_profile.php");

        deleteResponse.then()
                .statusCode(200);

        /*
         * STEP 9 - NEGATIVE CHECK
         */

        Response negativeResponse =
                given()
                        .header(
                                "x-api-key",
                                apiKey
                        )
                        .when()
                        .get(BASE_URL
                                + "/user/get_profile.php");

        int statusCode =
                negativeResponse.getStatusCode();

        Assert.assertTrue(
                statusCode == 401
                        || statusCode == 404,
                "Expected 401 or 404 after deletion"
        );
    }
}