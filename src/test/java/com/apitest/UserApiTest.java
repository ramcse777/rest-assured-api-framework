package com.apitest;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
public class UserApiTest {

    @BeforeClass
    public void setup(){
        RestAssured.baseURI="https://reqres.in/api";

    }

    @Test
    public void firstTest_Get_User_200(){
        given()
                .log().all()
                .baseUri("https://reqres.in/api")
                .header("Content-Type", "application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
        .when()
                .get("user/2")
        .then()
                .log().all()
                .statusCode(200)
                .body("data.name",equalTo("fuchsia rose"))
        ;

    }

    // ─────────────────────────────────────────
    // POSITIVE TESTS
    // ─────────────────────────────────────────

    @Test(description = "Get user by valid ID returns 200")
    public void getUser_ValidId_Returns200(){
        given()
                .log().ifValidationFails()
                .baseUri("https://reqres.in/api")
                .header("Content-Type", "application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
        .when()
                .get("user/2")

        .then()
                .statusCode(200);
    }
    @Test(description = "Get user by valid ID returns correct data")
    public void getUser_ValidId_ReturnsCorrectData(){
        given()
                .log().ifValidationFails()
                    .baseUri("https://reqres.in/api")
                    .header("Content-Type", "application/json")
                    .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                    .get("user/2")

                .then()
                    .statusCode(200)
                    .body("data.id",equalTo(2))
                    .body("data.year",equalTo(2001));
    }


    @Test(description = "Get user returns correct data types")
    public void getUser_ValidId_ReturnsCorrectDataTypes() {
        given()
                .log().ifValidationFails()
                .header("Content-Type", "application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                .get("/users/2")
                .then()
                .statusCode(200)
                .body("data.id",         isA(Integer.class))
                .body("data.first_name", isA(String.class))
                .body("data.email",      isA(String.class))
                .body("data.email",      containsString("@"));
    }
    @Test(description = "Get users list returns correct structure")
    public void getUsers_List_ReturnsCorrectStructure() {
        given()
                .log().ifValidationFails()
                .header("Content-Type", "application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")

        .when()
                .get("/users/2")
        .then()
                .statusCode(200)
                .body("data",notNullValue())
                .body("data.size()",equalTo(1))
                .body("data.id",notNullValue())
                .body("data[o].email",contains("@"))
        ;

    }

    // ─────────────────────────────────────────
    // NEGATIVE TESTS
    // ─────────────────────────────────────────

    @Test(description = "Get user with invalid ID returns 404")
    public void getUser_InvalidId_Returns404() {
        given()
                .log().ifValidationFails()
                .header("Content-Type", "application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                .get("/users/9999")
                .then()
                .statusCode(404)
                .body(equalTo("{}"))
        ;
    }
    @Test(description = "Response time check")
    public void testResponsetime(){
        given()
                .log().ifValidationFails()
                .header("Content-Type", "application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                .get("/users/2")
                .then()
                .statusCode(200)
                .time(lessThan(3000L));


    }
    @Test(description = "Extract")
    public void testExtract(){
        io.restassured.response.Response Response =  given()
                .log().ifValidationFails()
                .header("Accept","application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                .get("/users/2")
                .then()
                .statusCode(200)
                .extract()
                .response();
        System.out.println(Response.asString());
        System.out.println(Response.statusCode());
        System.out.println(Response.jsonPath().getString("data.year"));
        System.out.println(Response
                .jsonPath().getString("data.year"));

    }
    @Test(description = "Test More")
    public void testNesstedArray(){
        given()
                .log().ifValidationFails()
                .header("Accept","application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                .get("users")
                .then()
                .statusCode(200)
                .body("data[0].id",         equalTo(1))
// array size
                .body("data.size()",      equalTo(6))
                // array contains specific value anywhere
                .body("data.first_name",  hasItem("Janet"))
                .body("data.first_name",  hasItem("George"))
                // array contains ALL these values
                .body("data.first_name",  hasItems("Janet", "George", "Emma"))
                // every email in array contains @
                .body("data.email",       everyItem(containsString("@")))
                // every id is greater than 0
                .body("data.id",          everyItem(greaterThan(0)))
                ;
    }

    @Test
    public void level4_AllOfAssertions() {
        given()
                .log().ifValidationFails()
                .header("Accept","application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                .get("/users/2")
                .then()
                .statusCode(200)
                // allOf = AND — all conditions must be true
                .body("data.email", allOf(
                        notNullValue(),
                        isA(String.class),
                        containsString("@"),
                        containsString("."),
                        not(emptyString())
                ))
                // avatar URL checks
                .body("data.avatar", allOf(
                        startsWith("https://"),
                        endsWith(".jpg"),
                        containsString("reqres")
                ))
                //any od
                .body("data.first_name",anyOf(containsString("Janet"),
                                         containsString("George")
                        ));

    }

    @Test(description = "Test SoftAssert")
    public void testSoftAssert(){
        Response response = given()
                .log().ifValidationFails()
                .header("Accept","application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                .get("/users/2")
                .then()
                .statusCode(200)
                .extract().response();

        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(response.jsonPath().getString("data.first_name"),"Ram", "First name mismatch");
        softAssert.assertEquals(
                response.jsonPath().getString("data.email"),
                "janet.weaver@reqres.", "Email mismatch");

        softAssert.assertNotNull(
                response.jsonPath().getString("data.avatar"),
                "Avatar should not be null");

        softAssert.assertAll();
    }
    @Test
    public void level6_CustomAssertionMethods() {

        Response response = given()
                .header("Accept","application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                .get("/users/2")
                .then()
                .statusCode(200)
                .extract()
                .response();

        // One line replaces 10 assertions! ✅
        UserAssertions.AssertUserValidation(response);
    }

    //Header Validation
    @Test(description = "Header")
    public void headerValidation() {

       given()
                .header("Accept","application/json")
                .header("x-api-key","reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .when()
                .get("/users/2")
                .then()
                .statusCode(200)
               // .header("Content-Type", "application/json; charset=utf-8")
               .header("Content-Type",containsString("json"))
              ;

        // One line replaces 10 assertions! ✅

    }
}

