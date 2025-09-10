package com.orangehrm.utilities;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class ApiUtility {

    //Method to send the GET req
    public static Response sendGetRequest(String endpoint){
         return RestAssured.get(endpoint);
    }

    //Method to send the POST req
    public static Response sendPostRequest(String endpoint, String payLoad){
         return RestAssured.given().header("Content-Type", "application/json")
                 .body(payLoad)
                 .post(endpoint);
    }

    // Method to send the DELETE req
    public static Response sendDeleteRequest(String endpoint) {
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .delete(endpoint);
    }


    //Method to validate the response status
    public static boolean validateStatusCode(Response response, int statusCode){
        return response.getStatusCode() == statusCode;
    }

    // Method to extract values from JSON response
    public static String getJsonValues(Response response, String value){
        return response.jsonPath().getString(value);
    }




}
