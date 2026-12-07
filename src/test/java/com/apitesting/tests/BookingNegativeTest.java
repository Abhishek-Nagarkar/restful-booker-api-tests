package com.apitesting.tests;

import com.apitesting.data.BookingFactory;
import io.qameta.allure.*;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

/** What the API does when clients get it wrong. Usually where the real bugs live. */
@Epic("Restful-Booker API")
@Feature("Booking validation & security")
public class BookingNegativeTest extends BaseTest {

    private static final int NON_EXISTENT_ID = 999_999_999;
    private int existingId;

    @BeforeClass(alwaysRun = true)
    public void createTarget() {
        existingId = bookingClient.create(BookingFactory.random())
                .then().statusCode(200)
                .extract().path("bookingid");
    }

    @Story("Read")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = {"regression"}, description = "Unknown id returns 404")
    public void getNonExistentBooking() {
        bookingClient.getById(NON_EXISTENT_ID).then().statusCode(404);
    }

    @DataProvider(name = "badTokens")
    public Object[][] badTokens() {
        return new Object[][]{{""}, {"invalid-token"}, {"abc123"}};
    }

    @Story("Authorization")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"}, dataProvider = "badTokens",
          description = "PUT without a valid token is forbidden")
    public void updateWithoutValidTokenIsForbidden(String badToken) {
        bookingClient.update(existingId, BookingFactory.random(), badToken)
                .then().statusCode(403);
    }

    @Story("Authorization")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"}, dataProvider = "badTokens",
          description = "DELETE without a valid token is forbidden")
    public void deleteWithoutValidTokenIsForbidden(String badToken) {
        bookingClient.delete(existingId, badToken).then().statusCode(403);
        // and the booking must still exist
        bookingClient.getById(existingId).then().statusCode(200);
    }

    /*
     * Missing required fields: the API answers 500 Internal Server Error.
     * The correct answer would be 400 Bad Request. Logged as a finding in the README.
     */
    @Story("Input validation")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = {"regression"}, description = "Booking with missing required fields is rejected")
    public void createWithMissingFieldsIsRejected() {
        bookingClient.create(Map.of("firstname", "OnlyFirstName"))
                .then().statusCode(500);
    }
}
