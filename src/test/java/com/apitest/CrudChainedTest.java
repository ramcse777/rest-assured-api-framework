package com.apitest;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CrudChainedTest {
    protected RequestSpecification requestSpec;
    // Shared state across tests
    private String createdUserId;
    private String createdUserName;
    private String createdUserJob;

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://reqres.in/api";
       requestSpec= new RequestSpecBuilder()
                .addHeader("x-api-key", "reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
               .addHeader("Content-Type", "application/json")
              .addHeader("Accept", "*/*")
               .build();
               RestAssured.requestSpecification = requestSpec;
    }

    // ─────────────────────────────────────────
    // CREATE — POST
    // ─────────────────────────────────────────
    @Test(priority = 1 , description = "POST - Create a User")
    public void createUser_Valid_200(){
        File jsonFile = new File("C:\\Users\\ramcs\\IdeaProjects\\RestAssuredFramework\\src\\test\\resources\\json\\newUser.json");

        Response response = given().log().ifValidationFails()
                .contentType(ContentType.JSON)
                .body(jsonFile)
                .when()
                .post("https://reqres.in/api/users")
                .then()
                .log().all()
                .statusCode(201)
                .extract().response();

        createdUserId = response.jsonPath().getString("id");
        createdUserName = response.jsonPath().getString("name");
        createdUserJob  = response.jsonPath().getString("job");

        System.out.println("✅ Created user ID : " + createdUserId);
        System.out.println("✅ Created name    : " + createdUserName);
        System.out.println("✅ Created job     : " + createdUserJob);

    }

    @Test(priority = 2, description = "Get Created USer ID")
    //345
    public void read_User_Valid(){
        String id = createdUserId;

        given().log().ifValidationFails()
                .when()
                .get("https://reqres.in/api/user/2")
                .then()
                .statusCode(200)
                .body("data.id",         equalTo(2))
                .body("name",equalTo("Ram Kumar"));

    }
    // ─────────────────────────────────────────
    // UPDATE — PUT (full replace)
    // ─────────────────────────────────────────
    @Test(priority = 3 , description = "PUT - Full update returns 200")
    public void updateUser_Put_Returns200() {
        File jsonFile = new File("C:\\Users\\ramcs\\IdeaProjects\\RestAssuredFramework\\src\\test\\resources\\json\\newUser.json");

        given()
                .contentType(ContentType.JSON)
                .body("{ \"name\": \"John Updated\", \"job\": \"Senior QA\" }")
                .log().ifValidationFails()
                .when()
                .put("https://reqres.in/api/users/"+createdUserId)
                .then()
                .statusCode(200)
                .body("name",      equalTo("John Updated"))
                .body("job",       equalTo("Senior QA"))
                .body("updatedAt", notNullValue());
    }

    // ─────────────────────────────────────────
    // UPDATE — PATCH (partial update)
    // ─────────────────────────────────────────
    @Test(priority = 4, description = "PATCH - Partial update returns 200")
    public void updateUser_Patch_Returns200() {
        given()
                .contentType(ContentType.JSON)
                .body("{ \"job\": \"Lead QA Engineer\" }")
                .log().ifValidationFails()
                .when()
                .patch("/users/"+createdUserId)
                .then()
                .statusCode(200)
                .body("job",       equalTo("Lead QA Engineer"))
                .body("updatedAt", notNullValue());
    }

    // ─────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────
    @Test(priority = 5, description = "DELETE - Delete user returns 204")
    public void deleteUser_ValidId_Returns204() {
        given()
                .log().ifValidationFails()
                .when()
                .delete("/users/"+createdUserId)
                .then()
                .statusCode(204);
    }

    @Test(priority = 6,
            dependsOnMethods = "deleteUser_ValidId_Returns204",
            description = "VERIFY delete — user no longer accessible")

    public void step6_VerifyDelete() {
        // In real APIs — GET deleted resource returns 404
        given()
                .log().ifValidationFails()
                .when()
                .get("/users/"+createdUserId)   // non-existent user
                .then()
                .statusCode(404);
        System.out.println("✅ Delete verified — user no longer exists");
    }
}
