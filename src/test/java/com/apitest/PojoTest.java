package com.apitest;

import com.apitest.model.User;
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

public class PojoTest {
    protected RequestSpecification requestSpec;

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
    public void createPOJOUser_Valid_200(){
       //File jsonFile = new File("C:\\Users\\ramcs\\IdeaProjects\\RestAssuredFramework\\src\\test\\resources\\json\\newUser.json");

        User newUser = new User("Ram Kumar","Staff SDET");
        User createdUser=
         given().log().ifValidationFails()
                .contentType(ContentType.JSON)
                .body(newUser)
                .when()
                .post("https://reqres.in/api/users")
                .then()
                .log().all()
                .statusCode(201)
                //.extract().response();
                .extract().as(User.class);

        createdUser.toString();

        //asert
        assert createdUser.getName().equals("Ram Kumar")
                : "Name Mismatch";
    }
}
