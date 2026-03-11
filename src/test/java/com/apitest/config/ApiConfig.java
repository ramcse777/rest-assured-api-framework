package com.apitest.config;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static org.hamcrest.Matchers.*;

public class ApiConfig {

    private static final String BASE_URL = "https://reqres.in/api";

    // ─────────────────────────────────────────
    // REQUEST SPECIFICATIONS
    // ─────────────────────────────────────────

    // Base spec — used by all requests
    public static RequestSpecification getBaseRequestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .addHeader("x-api-key", "reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .build();
    }

    // Authenticated spec — adds auth token
    public static RequestSpecification getAuthRequestSpec(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(getBaseRequestSpec())
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    // ─────────────────────────────────────────
    // RESPONSE SPECIFICATIONS
    // ─────────────────────────────────────────

    // Base response spec — used by all responses
    public static ResponseSpecification getBaseResponseSpec() {
        return new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(3000L))
                .build();
    }

    // Success spec — 200 OK
    public static ResponseSpecification getSuccessResponseSpec() {
        return new ResponseSpecBuilder()
                .addResponseSpecification(getBaseResponseSpec())
                .expectStatusCode(200)
                .build();
    }

    // Created spec — 201 Created
    public static ResponseSpecification getCreatedResponseSpec() {
        return new ResponseSpecBuilder()
                .addResponseSpecification(getBaseResponseSpec())
                .expectStatusCode(201)
                .build();
    }
}