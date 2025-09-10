package com.orangehrm.test;

import com.orangehrm.utilities.ApiUtility;
import com.orangehrm.utilities.ExtentManager;
import com.orangehrm.utilities.RetryAnalyzer;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.io.IOException;

public class ApiTest {

    @Test
    public void verifyUserAPI() throws IOException {

        SoftAssert softAssert = new SoftAssert();

        String endPoint = "https://jsonplaceholder.typicode.com/users/1";
        ExtentManager.logStep("API Endpoint: "+endPoint);

        ExtentManager.logStep("Sending GET request to the API");
        Response response = ApiUtility.sendGetRequest(endPoint);

        ExtentManager.logStep("Validating API response status code");
        boolean isStatusCodeValid = ApiUtility.validateStatusCode(response,200);

        softAssert.assertTrue(isStatusCodeValid, "Status code is not as expected");

        if(isStatusCodeValid){
            ExtentManager.logStepValidationForAPI("Status code validation passed");
        }
        else {
            ExtentManager.logFailureApi("Status code validation failed");
        }
            //Validate username
            ExtentManager.logStep("Validate response body for username");
            String userName = ApiUtility.getJsonValues(response, "username");
            boolean isUserNameValid = "Bret".equals(userName);
            softAssert.assertTrue(isUserNameValid, "Username is not valid");

            if(isUserNameValid){
                ExtentManager.logStepValidationForAPI("Username validation successful!");
            }
            else{
                ExtentManager.logFailureApi("Username validation failed!");
            }

            //Validate email
            ExtentManager.logStep("Validate response body for username");
            String email = ApiUtility.getJsonValues(response, "email");
            boolean isEmailValid = "Sincere@april.biz".equals(email);
            softAssert.assertTrue(isEmailValid, "Email is not valid");

            if(isEmailValid){
                ExtentManager.logStepValidationForAPI("Email validation successful!");
            }
            else{
                ExtentManager.logFailureApi("Email validation failed!");
            }
            softAssert.assertAll();
        }
    }


