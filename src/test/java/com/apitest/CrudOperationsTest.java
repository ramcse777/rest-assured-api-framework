package com.apitest;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CrudOperationsTest {
    protected  RequestSpecification requestSpec;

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
    @Test(description = "PUT - Create a User")
    public void createUser_Valid_200(){
        File jsonFile = new File("C:\\Users\\ramcs\\IdeaProjects\\RestAssuredFramework\\src\\test\\resources\\json\\newUser.json");

        given().log().ifValidationFails()
                .contentType(ContentType.JSON)
                .body(jsonFile)
                .when()
                .post("https://reqres.in/api/users")
                .then()
                .log().all()
                .statusCode(201)
                .body("name",equalTo("Ram Kumar"))
                .body("id",        notNullValue())
                ;
    }

    @Test(description = "Get Created USer ID")
    //345
    public void read_User_Valid(){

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
    @Test(description = "PUT - Full update returns 200")
    public void updateUser_Put_Returns200() {
        File jsonFile = new File("C:\\Users\\ramcs\\IdeaProjects\\RestAssuredFramework\\src\\test\\resources\\json\\newUser.json");

        given()
                .contentType(ContentType.JSON)
                .body("{ \"name\": \"John Updated\", \"job\": \"Senior QA\" }")
                .log().ifValidationFails()
                .when()
                .put("https://reqres.in/api/users/2")
                .then()
                .statusCode(200)
                .body("name",      equalTo("John Updated"))
                .body("job",       equalTo("Senior QA"))
                .body("updatedAt", notNullValue());
    }

    // ─────────────────────────────────────────
    // UPDATE — PATCH (partial update)
    // ─────────────────────────────────────────
    @Test(description = "PATCH - Partial update returns 200")
    public void updateUser_Patch_Returns200() {
        given()
                .contentType(ContentType.JSON)
                .body("{ \"job\": \"Lead QA Engineer\" }")
                .log().ifValidationFails()
                .when()
                .patch("/users/345")
                .then()
                .statusCode(200)
                .body("job",       equalTo("Lead QA Engineer"))
                .body("updatedAt", notNullValue());
    }

    // ─────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────
    @Test(description = "DELETE - Delete user returns 204")
    public void deleteUser_ValidId_Returns204() {
        given()
                .log().ifValidationFails()
                .when()
                .delete("/users/345")
                .then()
                .statusCode(204);
    }
}
