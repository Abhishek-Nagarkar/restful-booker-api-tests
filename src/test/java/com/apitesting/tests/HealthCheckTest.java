package com.apitesting.tests;

import io.qameta.allure.*;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.lessThan;

@Epic("Restful-Booker API")
@Feature("Health")
public class HealthCheckTest extends BaseTest {

    @Story("Ping")
    @Severity(SeverityLevel.BLOCKER)
    @Test(groups = {"smoke"}, description = "API is up and answers quickly")
    public void pingReturns201() {
        bookingClient.ping()
                .then()
                .statusCode(201)                 // Restful-Booker returns 201 Created for /ping (quirk)
                .time(lessThan(5_000L));         // simple response-time guard, in ms
    }
}
