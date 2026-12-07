package org.dewqryp.fittrack.api.specification;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class RequestSpecFactory {
    private RequestSpecFactory() {

    }

    public static RequestSpecification unauthorizedSpec(){
        return new RequestSpecBuilder().setContentType(ContentType.JSON).build();
    }

    public static RequestSpecification authorizedSpec(String token){
        return new RequestSpecBuilder().setContentType(ContentType.JSON).addHeader("Authorization", "Bearer " + token).build();
    }

    public static RequestSpecification unauthorizedRequest(){
        return RestAssured.given().spec(unauthorizedSpec());
    }

    public static RequestSpecification authorizedRequest(String token){
        return RestAssured.given().spec(authorizedSpec(token));
    }
}
