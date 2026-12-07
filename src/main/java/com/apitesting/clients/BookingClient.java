package com.apitesting.clients;

import com.apitesting.models.Booking;
import com.apitesting.specs.Specs;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * Wraps every /booking endpoint ("service object" pattern, the API cousin of Page Objects).
 * Methods return the raw Response so each test decides what to assert.
 */
public class BookingClient {

    private static final String BOOKING = "/booking";
    private static final String BOOKING_BY_ID = "/booking/{id}";

    public Response getAll() {
        return given().spec(Specs.request())
                .when().get(BOOKING);
    }

    public Response getAllByName(String firstname, String lastname) {
        return given().spec(Specs.request())
                .queryParam("firstname", firstname)
                .queryParam("lastname", lastname)
                .when().get(BOOKING);
    }

    public Response getById(int id) {
        return given().spec(Specs.request())
                .pathParam("id", id)
                .when().get(BOOKING_BY_ID);
    }

    public Response create(Object body) {
        return given().spec(Specs.request())
                .body(body)
                .when().post(BOOKING);
    }

    public Response update(int id, Booking body, String token) {
        return given().spec(Specs.request())
                .cookie("token", token)
                .pathParam("id", id)
                .body(body)
                .when().put(BOOKING_BY_ID);
    }

    public Response partialUpdate(int id, Booking body, String token) {
        return given().spec(Specs.request())
                .cookie("token", token)
                .pathParam("id", id)
                .body(body)
                .when().patch(BOOKING_BY_ID);
    }

    public Response delete(int id, String token) {
        return given().spec(Specs.request())
                .cookie("token", token)
                .pathParam("id", id)
                .when().delete(BOOKING_BY_ID);
    }

    public Response ping() {
        return given().spec(Specs.request())
                .when().get("/ping");
    }
}
