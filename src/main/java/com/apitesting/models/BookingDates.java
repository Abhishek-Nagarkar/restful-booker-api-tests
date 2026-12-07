package com.apitesting.models;

/** Dates are ISO strings (yyyy-MM-dd) exactly as the API sends them. */
public record BookingDates(String checkin, String checkout) { }
