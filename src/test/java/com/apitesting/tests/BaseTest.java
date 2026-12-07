package com.apitesting.tests;

import com.apitesting.clients.AuthClient;
import com.apitesting.clients.BookingClient;
import com.apitesting.config.Config;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import org.testng.annotations.BeforeSuite;

public abstract class BaseTest {

    protected final BookingClient bookingClient = new BookingClient();
    protected final AuthClient authClient = new AuthClient();

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        // Fail fast instead of hanging forever if the API is down.
        RestAssured.config = RestAssuredConfig.config().httpClient(
                HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", 10_000)
                        .setParam("http.socket.timeout", 15_000));
        System.out.println("Running against: " + Config.baseUrl());
    }
}
