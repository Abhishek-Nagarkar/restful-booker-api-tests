package com.apitesting.tests;

import com.apitesting.data.BookingFactory;
import com.apitesting.models.Booking;
import com.apitesting.models.CreateBookingResponse;
import io.qameta.allure.*;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Happy-path CRUD. Every test creates its own booking, so tests can run
 * in any order (or in parallel) without depending on each other.
 */
@Epic("Restful-Booker API")
@Feature("Booking CRUD")
public class BookingCrudTest extends BaseTest {

    private String token;

    @BeforeClass(alwaysRun = true)
    public void getToken() {
        token = authClient.validToken();
    }

    /** Creates a booking and returns its id. */
    private int createAndGetId(Booking booking) {
        return bookingClient.create(booking)
                .then().statusCode(200)
                .extract().path("bookingid");
    }

    @Story("Create")
    @Severity(SeverityLevel.BLOCKER)
    @Test(groups = {"smoke"}, description = "POST /booking creates a booking and echoes it back")
    public void createBooking() {
        Booking request = BookingFactory.random();

        CreateBookingResponse response = bookingClient.create(request)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/create-booking-response.json"))
                .extract().as(CreateBookingResponse.class);   // JSON -> Java record (deserialization)

        assertEquals(response.booking(), request, "Response body should match what we sent");
        assertTrue(response.bookingid() > 0, "bookingid should be positive");
    }

    @Story("Read")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"smoke"}, description = "GET /booking/{id} returns the stored booking")
    public void getBookingById() {
        Booking request = BookingFactory.random();
        int id = createAndGetId(request);

        Booking fetched = bookingClient.getById(id)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking.json"))
                .extract().as(Booking.class);

        assertEquals(fetched, request);
    }

    @Story("Search")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = {"regression"}, description = "GET /booking lists ids, and filtering by name finds ours")
    public void filterBookingsByName() {
        Booking request = BookingFactory.random();
        int id = createAndGetId(request);

        bookingClient.getAll()
                .then().statusCode(200)
                .body("$", not(empty()))
                .body("bookingid", everyItem(greaterThan(0)));

        bookingClient.getAllByName(request.firstname(), request.lastname())
                .then().statusCode(200)
                .body("bookingid", hasItem(id));
    }

    @Story("Update")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"}, description = "PUT /booking/{id} replaces the whole booking")
    public void updateBooking() {
        int id = createAndGetId(BookingFactory.random());
        Booking updated = BookingFactory.random();

        Booking response = bookingClient.update(id, updated, token)
                .then().statusCode(200)
                .extract().as(Booking.class);
        assertEquals(response, updated);

        // Verify it actually persisted, not just that the response looked right.
        assertEquals(bookingClient.getById(id).as(Booking.class), updated);
    }

    @Story("Update")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = {"regression"}, description = "PATCH /booking/{id} changes only the fields sent")
    public void partialUpdateBooking() {
        Booking original = BookingFactory.random();
        int id = createAndGetId(original);

        Booking patch = new Booking("Patched", null, 999, null, null, null);

        bookingClient.partialUpdate(id, patch, token)
                .then().statusCode(200)
                .body("firstname", equalTo("Patched"))
                .body("totalprice", equalTo(999))
                // untouched fields keep their old values
                .body("lastname", equalTo(original.lastname()))
                .body("bookingdates.checkin", equalTo(original.bookingdates().checkin()));
    }

    @Story("Delete")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"smoke"}, description = "DELETE /booking/{id} removes the booking")
    public void deleteBooking() {
        int id = createAndGetId(BookingFactory.random());

        bookingClient.delete(id, token)
                .then().statusCode(201);   // quirk: API returns 201 Created on delete

        bookingClient.getById(id)
                .then().statusCode(404);
    }
}
