package com.apitest;

import io.restassured.response.Response;
import org.testng.asserts.SoftAssert;

public class UserAssertions {

    public static void AssertUserValidation(Response response){
        SoftAssert softAssert = new SoftAssert();

        softAssert.assertNotNull(response.jsonPath().get("data.id"),"ID Cannot be null");
        softAssert.assertTrue(response.jsonPath().getInt("data.id")>0,"ID should be postive");
        softAssert.assertTrue(response.jsonPath().getString("data.email").contains("@"),"Not a valid Email");

        softAssert.assertAll();
    }
}
