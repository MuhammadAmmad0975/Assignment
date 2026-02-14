package utils;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;

public class BaseTest {

    public RequestSpecification request;

    public BaseTest() {
        RestAssured.baseURI = Config.BASE_URL;
        request = RestAssured.given();
        request.header("Content-Type", "application/json");
    }
}
