package com.hapifyme.api.base;

import io.restassured.RestAssured;

import org.testng.annotations.BeforeClass;

public class BaseTest {

    protected static final String BASE_URL =
            "https://your-api-url.com";

    @BeforeClass
    public void setup() {

        RestAssured.baseURI = BASE_URL;

        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}