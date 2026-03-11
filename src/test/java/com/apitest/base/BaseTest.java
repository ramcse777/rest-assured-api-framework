package com.apitest.base;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseLogSpecification;
import io.restassured.specification.ResponseSpecification;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import static org.hamcrest.Matchers.lessThan;

public class BaseTest {
    protected RequestSpecification requestSpec;
    protected ResponseSpecification responseSpec;

    // ─────────────────────────────────────────
    // BEFORE CLASS — runs once per test class
    // ─────────────────────────────────────────
    @BeforeClass
    public void SetUpClass(){
        System.out.println("\n========================================");
        System.out.println("Class Name ->"+this.getClass().getName());
        System.out.println("\n========================================");
        RestAssured.baseURI="https://reqres.in/api";
        requestSpec = new RequestSpecBuilder()
                .addHeader("x-api-key", "reqres_554fea8cf33d4e9b9412865a9bcfdfe5")
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON)
                .log(io.restassured.filter.log.LogDetail.URI)
                .addFilter(new AllureRestAssured())
                .build();
        // Build reusable RESPONSE specification
       responseSpec =new ResponseSpecBuilder()
               .expectContentType(ContentType.JSON)
               .build();

    }

    @BeforeMethod
    public void setupMethod(java.lang.reflect.Method method){
        System.out.println("\n running ->"+method.getName());
    }

    @AfterMethod
    public void tearDown(java.lang.reflect.Method method, ITestResult result){
        System.out.println(result.getMethod().getMethodName()+"=>"+result.isSuccess());
        String status = result.isSuccess() ? "PASS":"FAIL";
        System.out.println("Result :"+status+"=>"+result.getMethod().getMethodName());
        //failure to handle
        if (!result.isSuccess() && result.getThrowable() != null) {
            System.out.println("  Reason: "
                    + result.getThrowable().getMessage());
        }

    }
    @AfterClass
    public void teardownClass() {
        System.out.println("\n========================================");
        System.out.println("■ Finished: "
                + this.getClass().getSimpleName());
        System.out.println("========================================\n");

        // Reset RestAssured to defaults
        RestAssured.reset();
    }


}
