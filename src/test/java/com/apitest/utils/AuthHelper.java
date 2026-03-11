package com.apitest.utils;

import com.apitest.config.ApiConfig;
import io.restassured.response.Response;

import static io.restassured.RestAssured.*;

public class AuthHelper {

    // Valid credentials
    private static final String VALID_EMAIL    =
            "eve.holt@reqres.in";
    private static final String VALID_PASSWORD =
            "cityslicka";

    // ─────────────────────────────────────────
    // Get fresh token — call this from any test!
    // ─────────────────────────────────────────
    public static String getAuthToken() {

        Response response = given()
                .spec(ApiConfig.getBaseRequestSpec())
                .body("{ " +
                        "\"email\": \"" + VALID_EMAIL + "\", " +
                        "\"password\": \"" + VALID_PASSWORD + "\" " +
                        "}")
                .when()
                .post("/login")
                .then()
                .statusCode(200)
                .extract()
                .response();

        String token = response.jsonPath().getString("token");

        System.out.println("🔑 Fresh token obtained: " + token);
        return token;
    }

    // ─────────────────────────────────────────
    // Get auth header value — ready to inject!
    // ─────────────────────────────────────────
    public static String getBearerHeader() {
        return "Bearer " + getAuthToken();
    }

    // ─────────────────────────────────────────
    // Get authenticated request spec
    // ─────────────────────────────────────────
    public static io.restassured.specification
            .RequestSpecification getAuthSpec() {

        return io.restassured.RestAssured.given()
                .spec(ApiConfig.getBaseRequestSpec())
                .header("Authorization", getBearerHeader());
    }
}