package com.apitesting.models;

/** Response of POST /booking: {"bookingid": 1, "booking": {...}} */
public record CreateBookingResponse(int bookingid, Booking booking) { }
