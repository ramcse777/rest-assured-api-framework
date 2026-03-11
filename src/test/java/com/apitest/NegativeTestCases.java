package com.apitest;

import com.apitest.base.BaseTest;
import com.apitest.config.ApiConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class NegativeTestCases extends BaseTest {

    @Test(priority = 1,description = "Negative Test - Post with Missing Field")
    public void tc001_createUser_MissingName_HandledGracefully(){
       Response response= given().spec(ApiConfig.getBaseRequestSpec())
               .body("{ \"job\": \"QA Engineer\" }") //missing name
               .log().ifValidationFails()
               .when()
               .post("https://reqres.in/api/users")
               .then()
               .statusCode(anyOf(equalTo(201),equalTo(404),equalTo(400)))
               .statusCode(not(equalTo(500)))
               .extract().response();
        System.out.println("Status Code "+response.getStatusCode());
        System.out.println("✅ TC001: Missing name handled gracefully");
    }
    // ─────────────────────────────────────────
    // TEST 2: Missing ALL Fields
    // ─────────────────────────────────────────
    @Test(
            priority = 2,
            description = "TC002 - POST with completely empty body"
    )
    public void tc002_createUser_EmptyBody_HandledGracefully() {

        given()
                .spec(ApiConfig.getBaseRequestSpec())
                .body("{}")                    // empty JSON object
                .log().ifValidationFails()
                .when()
                .post("/users")
                .then()
                .statusCode(anyOf(equalTo(400), equalTo(201)))
                .statusCode(not(equalTo(500))) // must not crash!
        // Error message should be meaningful
        // Real APIs: .body("error", notNullValue())
        ;

        System.out.println("✅ TC002: Empty body handled gracefully");
    }


    // ─────────────────────────────────────────
    // TEST 3: Wrong Data Type — Integer as String
    // ─────────────────────────────────────────
    @Test(
            priority = 3,
            description = "TC003 - GET user with string ID instead of integer"
    )
    public void tc003_getUser_StringId_HandledGracefully() {

        given().spec(ApiConfig.getBaseRequestSpec())
                .when()
                .get("/users/abc")
                .then()
                .statusCode(anyOf(equalTo(404),equalTo(200)))
                .statusCode(not(equalTo(500)));
        System.out.println("✅ TC003: String ID handled gracefully");

    }

    // ─────────────────────────────────────────
    // TEST 4: Invalid Value — Negative ID
    // ─────────────────────────────────────────
    @Test(
            priority = 4,
            description = "TC004 - GET user with negative ID"
    )
    public void tc004_getUser_NegativeId_Returns404() {

        given()
                .spec(ApiConfig.getBaseRequestSpec())
                .log().ifValidationFails()
                .when()
                .get("/users/-1")              // negative ID
                .then()
                .statusCode(anyOf(
                        equalTo(404),              // not found
                        equalTo(400)               // bad request
                ))
                .statusCode(not(equalTo(200))) // must NOT return data!
                .statusCode(not(equalTo(500)));

        System.out.println("✅ TC004: Negative ID handled gracefully");
    }

    // ─────────────────────────────────────────
    // TEST 5: Invalid Value — Zero ID
    // ─────────────────────────────────────────
    @Test(
            priority = 5,
            description = "TC005 - GET user with ID = 0"
    )
    public void tc005_getUser_ZeroId_Returns404() {

        given()
                .spec(ApiConfig.getBaseRequestSpec())
                .log().ifValidationFails()
                .when()
                .get("/users/0")               // zero is invalid ID
                .then()
                .statusCode(anyOf(
                        equalTo(404),
                        equalTo(400)
                ))
                .statusCode(not(equalTo(500)));

        System.out.println("✅ TC005: Zero ID handled gracefully");
    }

    // ─────────────────────────────────────────
    // TEST 6: Missing Content-Type Header
    // ─────────────────────────────────────────
    @Test(
            priority = 6,
            description = "TC006 - POST without Content-Type header"
    )
    public void tc006_createUser_MissingContentType_HandledGracefully() {

        given()
                .baseUri("https://reqres.in/api")
                // NO Content-Type header!
                .body("{ \"name\": \"John\", \"job\": \"QA\" }")
                .log().ifValidationFails()
                .when()
                .post("/users")
                .then()
                // Some APIs reject without Content-Type → 415
                // reqres.in is forgiving → 201
                .statusCode(anyOf(
                        equalTo(415),              // unsupported media type
                        equalTo(400),              // bad request
                        equalTo(201)               // reqres is forgiving
                ))
                .statusCode(not(equalTo(500)));

        System.out.println("✅ TC006: Missing Content-Type handled");
    }
    // ─────────────────────────────────────────
    // TEST 7: Wrong Password
    // ─────────────────────────────────────────
    @Test(
            priority = 7,
            description = "TC008 - Missing AUth"
    )
    public void tc007_login_WrongPassword_Returns400() {

        given() .log().all()
                .baseUri("https://reqres.in/api")
                .header("Content-Type", "application/json")
               // .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                .get("user/2")
                .then()
                .log().all()
                .statusCode(403)
                .statusCode(not(equalTo(500)));

        System.out.println("✅ TC007: Wrong password correctly rejected");
    }
    // ─────────────────────────────────────────
    // TEST 8: Non-Existent Endpoint
    // ─────────────────────────────────────────
    @Test(
            priority = 8,
            description = "TC010 - GET non-existent endpoint returns 404"
    )
    public void tc010_nonExistentEndpoint_Returns404() {

        given()
                .spec(ApiConfig.getBaseRequestSpec())
                .log().all()
                .when()
                .get("/this-endpoint-does-not-exist")
                .then()
                .statusCode(404)
                // Must not expose internal details
                .statusCode(not(equalTo(500)))
                // No stack trace in response!
                .body(not(containsString("Exception")))
                .body(not(containsString("stack trace")))
                .body(not(containsString("at com.")));

        System.out.println("✅ TC08: Non-existent endpoint returns 404");
    }
    @Test(priority = 9, description = "BONUS 1 - SQL injection in login")
    public void tc009_login_SqlInjection_Rejected() {
        given()
                .spec(ApiConfig.getBaseRequestSpec())
                .body("{ " +
                        "\"email\": \"' OR '1'='1\", " +  // SQL injection!
                        "\"password\": \"' OR '1'='1\" " +
                        "}")
                .when()
                .post("/login")
                .then()
                // Must reject — never return 200 with token!
                .statusCode(not(equalTo(200)))
                .statusCode(not(equalTo(500)))  // no DB errors exposed!
                .body(not(containsString("SQL")))
                .body(not(containsString("syntax")));

        System.out.println("✅ SQL injection rejected");
    }
    // BONUS 2: XSS attempt in request body
    @Test(priority = 10, description = "BONUS 2 - XSS in request body")
    public void tc010_createUser_XssPayload_Sanitized() {
        given()
                .spec(ApiConfig.getBaseRequestSpec())
                .body("{ " +
                        "\"name\": \"<script>alert('xss')</script>\", " +
                        "\"job\": \"QA\" " +
                        "}")
                .when()
                .post("/users")
                .then()
                .statusCode(anyOf(equalTo(400), equalTo(201)))
                .statusCode(not(equalTo(500)))
                // If accepted, script tags should be sanitized
                .body(not(containsString("<script>")));

        System.out.println("✅ XSS payload sanitized");
    }

    // BONUS 3: Extremely large payload
    @Test(priority = 11, description = "BONUS 3 - Oversized payload handled")
    public void tc011_createUser_LargePayload_HandledGracefully() {

        // Generate 10,000 character string
        String hugeValue = "A".repeat(10000);

        given()
                .spec(ApiConfig.getBaseRequestSpec())
                .body("{ " +
                        "\"name\": \"" + hugeValue + "\", " +
                        "\"job\": \"QA\" " +
                        "}")
                .when()
                .post("/users")
                .then()
                // Should return 400 or 413 (payload too large)
                // Must never crash → no 500!
                .statusCode(anyOf(
                        equalTo(400),   // bad request
                        equalTo(413),   // payload too large
                        equalTo(201)    // reqres is forgiving
                ))
                .statusCode(not(equalTo(500)));

        System.out.println("✅  Large payload handled gracefully");
    }

    @Test(priority = 12, description = "BONUS 5 - Wrong HTTP method returns 405")
    public void tc012_wrongHttpMethod_Returns405() {
        given()
                .spec(ApiConfig.getBaseRequestSpec())
                .when()
                // DELETE on /users (list) — should not be allowed!
                .delete("/users")
                .then()
                .statusCode(anyOf(
                        equalTo(405),   // method not allowed ✅
                        equalTo(404),   // not found
                        equalTo(400)    // bad request
                ))
                .statusCode(not(equalTo(200)))
                .statusCode(not(equalTo(500)));

        System.out.println("✅  Wrong HTTP method rejected");
    }

}
