package com.apitesting.clients;

import com.apitesting.config.Config;
import com.apitesting.models.AuthRequest;
import com.apitesting.specs.Specs;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/** Wraps the /auth endpoint. Tests talk to clients, never to raw URLs. */
public class AuthClient {

    @Step("Request auth token for user '{credentials.username}'")
    public Response createToken(AuthRequest credentials) {
        return given()
                .spec(Specs.request())
                .body(credentials)
            .when()
                .post("/auth");
    }

    /** Convenience for tests that just need a valid token. */
    @Step("Get a valid auth token")
    public String validToken() {
        return createToken(new AuthRequest(Config.username(), Config.password()))
                .then().statusCode(200)
                .extract().path("token");
    }
}
