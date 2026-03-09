package com.apitest;

import com.apitest.base.BaseTest;
import com.apitest.config.ApiConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CrudWithSetupTeardownTest extends BaseTest {
    private String createdUserId;

    @Test(priority = 1 , description = "POST - Create a User")
    public void createUser_Valid_200(){
        File jsonFile = new File("C:\\Users\\ramcs\\IdeaProjects\\RestAssuredFramework\\src\\test\\resources\\json\\newUser.json");

        Response response = given()
                .spec(ApiConfig.getBaseRequestSpec())
                .log().ifValidationFails()
                .contentType(ContentType.JSON)
                .body(jsonFile)
                .when()
                .post("https://reqres.in/api/users")
                .then()
                .log().ifValidationFails()
                .statusCode(201)
                .extract().response();

        createdUserId = response.jsonPath().getString("id");
        String createdUserName = response.jsonPath().getString("name");
        String createdUserJob  = response.jsonPath().getString("job");

        System.out.println("✅ Created user ID : " + createdUserId);
        System.out.println("✅ Created name    : " + createdUserName);
        System.out.println("✅ Created job     : " + createdUserJob);
    }
    @Test(priority = 2, description = "GET user — clean with specs")
    public void getUser_WithSpecs() {
        given()
                .spec(requestSpec)         // reuse request spec!
                .when()
                .get("/users/2")
                .then()
                .spec(responseSpec)        // reuse response spec!
                .statusCode(200)
                .body("data.id", equalTo(2));
    }

    @Test(priority = 3 , description = "PUT - Full update returns 200")
    public void updateUser_Put_Returns200() {
        File jsonFile = new File("C:\\Users\\ramcs\\IdeaProjects\\RestAssuredFramework\\src\\test\\resources\\json\\newUser.json");

        given()
                .spec(ApiConfig.getBaseRequestSpec())
                .body("{ \"name\": \"John Updated\", \"job\": \"Senior QA\" }")
                .log().ifValidationFails()
                .when()
                .put("https://reqres.in/api/users/"+createdUserId)
                .then()
                .spec(ApiConfig.getSuccessResponseSpec())
                .body("name",      equalTo("John Updated"))
                .body("job",       equalTo("Senior QA"))
                .body("updatedAt", notNullValue());
    }

    @AfterClass
    public void cleanupTestData() {
        System.out.println("→ Cleaning up test data...");

        // Delete created user
        // In real APIs: delete("/users/" + createdUserId)


        System.out.println("✅ Test data cleaned up — ID: "
                + createdUserId);

        super.teardownClass(); // call parent teardown last!
    }
}
