package com.apitest;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.*;
import static org.hamcrest.Matchers.equalTo;

public class SchemaValidationTest {
    protected  RequestSpecification requestSpec;
    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://reqres.in/api";
       /* RestAssured.requestSpecification = RestAssured.given()
                .header("Content-Type", "application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .log().ifValidationFails();

        */
        requestSpec= new RequestSpecBuilder()
                .addHeader("x-api-key", "reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "*/*")
                .build();
        RestAssured.requestSpecification = requestSpec;


    }
    @Test(description = "Get user by valid ID returns 200")
    public void getUser_ValidId_Returns200(){
        given()
                .log().ifValidationFails()
                .baseUri("https://reqres.in/api")
                .header("Content-Type", "application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                .get("users/2")

                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }

    @Test(description = "Schema validation PLUS field assertions")
    public void getUser_SchemaAndFieldAssertions() {
        given()
                .spec(requestSpec)
                .when()
                .get("/users/2")
                .then()
                .statusCode(200)

                // Schema validates STRUCTURE
                .body(matchesJsonSchemaInClasspath(
                        "schemas/user-schema.json"))

                // Field assertions validate SPECIFIC VALUES
                .body("data.id",         equalTo(2))
                .body("data.first_name", equalTo("Janet"))
                .body("data.email",      equalTo("janet.weaver@reqres.in"));
    }
}
