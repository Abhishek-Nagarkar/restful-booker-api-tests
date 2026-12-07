package com.apitesting.specs;

import com.apitesting.config.Config;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.ErrorLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * One place for everything every request shares: base URL, headers, logging.
 * If the base URL or a header changes, only this file changes.
 *
 * A new spec is built per call, so parallel threads never share a mutable object.
 */
public final class Specs {

    private Specs() { }

    public static RequestSpecification request() {
        return new RequestSpecBuilder()
                .setBaseUri(Config.baseUrl())
                .setContentType(ContentType.JSON)
                // Plain string on purpose: ContentType.JSON would send
                // "application/json, application/javascript, text/javascript, text/json",
                // and POST /booking rejects anything but exactly "application/json" with 418.
                .setAccept("application/json")
                // Attaches the full request + response to the Allure report for every call.
                .addFilter(new AllureRestAssured())
                // Prints the full request + response to the console when the server answers 4xx/5xx.
                .addFilter(new ErrorLoggingFilter())
                .build();
    }
}
