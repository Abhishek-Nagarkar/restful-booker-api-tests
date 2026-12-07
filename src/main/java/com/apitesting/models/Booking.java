package com.apitesting.models;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request/response body for a booking.
 * A Java record gives us equals() for free, so a whole response can be
 * compared to the request in one assertion.
 * NON_NULL lets the same type serve PATCH bodies (only send fields that are set).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Booking(
        String firstname,
        String lastname,
        Integer totalprice,
        Boolean depositpaid,
        BookingDates bookingdates,
        String additionalneeds) { }
