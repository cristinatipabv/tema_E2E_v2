package com.hapifyme.api.utils;

import io.restassured.response.Response;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;

public class ApiPoller {

    public static String waitForConfirmationToken(
            String baseUrl,
            String apiKey,
            Integer userId
    ) {

        AtomicReference<String> tokenHolder =
                new AtomicReference<>();

        await()
                .atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(2))
                .until(() -> {

                    Response response =
                            given()
                                    .header("x-api-key", apiKey)
                                    .queryParam("user_id", userId)
                                    .when()
                                    .get(baseUrl
                                            + "/user/retrieve_token.php");

                    String token =
                            response.jsonPath()
                                    .getString("confirmation_token");

                    if (token != null
                            && !token.isBlank()) {

                        tokenHolder.set(token);
                        return true;
                    }

                    return false;
                });

        return tokenHolder.get();
    }
}