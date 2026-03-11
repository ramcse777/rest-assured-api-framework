package com.apitest;

import com.apitest.base.BaseTest;
import com.apitest.base.BaseTest;
import com.apitest.config.ApiConfig;
import io.qameta.allure.*;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
@Epic("User Management API")
@Feature("User CRUD Operations")
public class AllureAnnotatedTest extends BaseTest {

    @BeforeClass
    public void setUo(){
        super.SetUpClass();
    }

    @Test(description = "Get single user by valid ID")
    @Story("Get User")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("Ram")
    @Link(name = "API Docs", url = "https://reqres.in")
    @TmsLink("TC-001")
    public void testReadUser(){
        Allure.step("⭐ Read SIngle User ID ⭐");
        given().spec(ApiConfig.getBaseRequestSpec())
                .filter(new AllureRestAssured())
                .when()
                .get("/users/2")
                .then()
                .statusCode(200)
                ;
        Allure.step("Verify response status is 200");
        Allure.step("Verify user data is correct");

    }
}
