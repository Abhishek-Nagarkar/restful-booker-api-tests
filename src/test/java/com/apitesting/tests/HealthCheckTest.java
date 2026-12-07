package com.apitesting.tests;

import org.testng.annotations.Test;

import static org.hamcrest.Matchers.lessThan;

public class HealthCheckTest extends BaseTest {

    @Test(groups = {"smoke"}, description = "API is up and answers quickly")
    public void pingReturns201() {
        bookingClient.ping()
                .then()
                .statusCode(201)                 // Restful-Booker returns 201 Created for /ping (quirk)
                .time(lessThan(5_000L));         // simple response-time guard, in ms
    }
}
