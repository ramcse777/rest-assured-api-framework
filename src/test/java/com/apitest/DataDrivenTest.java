package com.apitest;

import com.apitest.base.BaseTest;
import com.apitest.config.ApiConfig;
import com.apitest.utils.TestDataLoader;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.HashMap;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class DataDrivenTest extends BaseTest {
    @BeforeClass
    public void setup(){
        super.SetUpClass();
    }

    @DataProvider(name = "Valid User")
    public Object[][] getUserData() {
        return new Object[][] {
                // name,         job,              expectedStatus
                { "John Doe",    "QA Engineer",    201 },
                { "Jane Smith",  "Developer",      201 },
                { "Bob Wilson",  "Product Manager",201 },
                { "Alice Brown", "DevOps",         201 },
                { "Charlie Day", "Scrum Master",   201 }
        };

    }

    @Test(description = "Test Test Data Internal",dataProvider = "Valid User")
    public void createMultipleuser(String name , String job , int statusCode){
        System.out.println("Testing for "+name+"=>"+job+"=>"+statusCode);
        given().spec(ApiConfig.getBaseRequestSpec())
                .body("{ " +
                        "\"name\": \"" + name + "\", " +
                        "\"job\": \""  + job  + "\" " +
                        "}")
                .when()
                .post("/users")
                .then()
                .statusCode(statusCode)
                .body("name",equalTo(name))
                .body("id",notNullValue());
    }


    // ─────────────────────────────────────────
    // DATA PROVIDER 2: Invalid login attempts
    // ─────────────────────────────────────────
    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() {
        return new Object[][] {
                // email,                    password,       expectedStatus, expectedError
                { "wrong@email.com",         "cityslicka",   400, "user not found"    },
                { "eve.holt@reqres.in",      "wrongpass",    400, "user not found"    },
                { "",                        "cityslicka",   400, "Missing email or username" },
                { "eve.holt@reqres.in",      "",             400, "Missing password"  },
                { "notanemail",              "password",     400, "user not found"    }
        };
    }

    @Test(
            dataProvider = "invalidLoginData",
            description  = "Login fails with invalid credentials"
    )
    public void login_InvalidCredentials_Returns400(
            String email,
            String password,
            int    expectedStatus,
            String expectedError) {

        System.out.println(
                "  → Testing: email=" + email);

        given()
                .spec(ApiConfig.getBaseRequestSpec())
                .body("{ " +
                        "\"email\": \""    + email    + "\", " +
                        "\"password\": \"" + password + "\" " +
                        "}")
                .log().ifValidationFails()
                .when()
                .post("/login")
                .then()
                .statusCode(expectedStatus)
                .body("error", notNullValue());
    }

    //Json Testing
    @DataProvider(name = "userDataFromJson")
    public Object[][] userDataFromJson() {
        return TestDataLoader.toDataProvider(
                "users.json",
                "name", "job", "expectedStatus", "scenario"
        );
    }
    @Test(
            dataProvider = "userDataFromJson",
            description  = "Create users from JSON test data file"
    )
    public void createUser_FromJsonFile(
            String name,
            String job,
            int    expectedStatus,
            String scenario) {

        System.out.println(
                "  → Scenario: " + scenario);

        given()
                .spec(ApiConfig.getBaseRequestSpec())
                .body("{ " +
                        "\"name\": \"" + name + "\", " +
                        "\"job\": \""  + job  + "\" " +
                        "}")
                .log().ifValidationFails()
                .when()
                .post("/users")
                .then()
                .statusCode(expectedStatus)
                .body("name", equalTo(name))
                .body("id",   notNullValue());
    }

//Data driven based on map
    @DataProvider(name = "loginScenariosMap")
    public Object[][] loginmmap () {
        return new Object[][] {

                { new java.util.HashMap<String, Object>() {{
                    put("scenario",       "Valid login");
                    put("email",          "eve.holt@reqres.in");
                    put("password",       "cityslicka");
                    put("expectedStatus", 200);
                    put("expectToken",    true);
                }}},

                { new java.util.HashMap<String, Object>() {{
                    put("scenario",       "Wrong password");
                    put("email",          "eve.holt@reqres.in");
                    put("password",       "wrongpass");
                    put("expectedStatus", 400);
                    put("expectToken",    false);
                }}},

                { new java.util.HashMap<String, Object>() {{
                    put("scenario",       "Missing email");
                    put("email",          "");
                    put("password",       "cityslicka");
                    put("expectedStatus", 400);
                    put("expectToken",    false);
                }}}
        };
    }

    @Test(dataProvider="loginScenariosMap",description = "Hashmap syle")
    public void login_MultipleScenarios_HashMap(
            java.util.Map<String, Object> testData) {

        String  scenario       = (String)  testData.get("scenario");
        String  email          = (String)  testData.get("email");
        String  password       = (String)  testData.get("password");
        int     expectedStatus = (Integer) testData.get("expectedStatus");
        boolean expectToken    = (Boolean) testData.get("expectToken");

        System.out.println("  → Scenario: " + scenario);

        var response = given()
                .spec(ApiConfig.getBaseRequestSpec())
                .body("{ " +
                        "\"email\": \""    + email    + "\", " +
                        "\"password\": \"" + password + "\" " +
                        "}")
                .log().ifValidationFails()
                .when()
                .post("/login")
                .then()
                .statusCode(expectedStatus)
                .extract()
                .response();

        // Conditional assertion based on scenario
        if (expectToken) {
            assert response.jsonPath()
                    .getString("token") != null
                    : "Token expected but not returned!";

            System.out.println("  ✅ Token received as expected");
        } else {
            assert response.jsonPath()
                    .getString("token") == null
                    : "Token should NOT be returned on failure!";

            System.out.println("  ✅ No token — correct!");
        }
    }

    @Test(description = "Response time consistent across 5 runs")
    public void assertResponseTime_Consistency() {

        int     runs     = 10;
        long    maxTime  = 2000L;
        long[]  times    = new long[runs];
        long    total    = 0;

        for (int i = 0; i < runs; i++) {
            times[i] = given()
                    .spec(ApiConfig.getBaseRequestSpec())
                    .when()
                    .get("/users/2")
                    .then()
                    .statusCode(200)
                    .extract()
                    .response()
                    .time();

            total += times[i];
            System.out.printf(
                    "  Run %d: %dms%n", i + 1, times[i]);
        }

        long average = total / runs;
        long max     = java.util.Arrays.stream(times).max().getAsLong();
        long min     = java.util.Arrays.stream(times).min().getAsLong();

        System.out.println("  ─────────────────────");
        System.out.println("  Average : " + average + "ms");
        System.out.println("  Min     : " + min     + "ms");
        System.out.println("  Max     : " + max     + "ms");
        System.out.println("  Spread  : " + (max - min) + "ms");

        // All runs must be within threshold
        SoftAssert soft = new SoftAssert();
        for (int i = 0; i < runs; i++) {
            soft.assertTrue(times[i] < maxTime,
                    "Run " + (i+1) + " too slow: " + times[i] + "ms");
        }

        // Average must be fast
        soft.assertTrue(average < maxTime,
                "Average too slow: " + average + "ms");

        // Spread shouldn't be huge — inconsistency = instability!
        soft.assertTrue((max - min) < 1000,
                "Too inconsistent! Spread: " + (max - min) + "ms");

        soft.assertAll();
    }
}
