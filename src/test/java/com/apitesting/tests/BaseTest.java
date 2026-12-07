package com.apitesting.tests;

import com.apitesting.clients.AuthClient;
import com.apitesting.clients.BookingClient;
import com.apitesting.config.Config;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import org.testng.annotations.BeforeSuite;

import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public abstract class BaseTest {

    protected final BookingClient bookingClient = new BookingClient();
    protected final AuthClient authClient = new AuthClient();

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() throws IOException {
        // Fail fast instead of hanging forever if the API is down.
        RestAssured.config = RestAssuredConfig.config().httpClient(
                HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", 10_000)
                        .setParam("http.socket.timeout", 15_000));
        System.out.printf("Running against: %s (env=%s)%n", Config.baseUrl(), Config.env());
        writeAllureEnvironment();
    }

    /** Fills the "Environment" widget on the Allure report's overview page. */
    private void writeAllureEnvironment() throws IOException {
        Path dir = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        Files.createDirectories(dir);

        Properties env = new Properties();
        env.setProperty("Environment", Config.env());
        env.setProperty("Base URL", Config.baseUrl());
        env.setProperty("Java", System.getProperty("java.version"));
        env.setProperty("OS", System.getProperty("os.name"));
        try (Writer w = Files.newBufferedWriter(dir.resolve("environment.properties"))) {
            env.store(w, null);
        }

        // Groups failures into readable buckets on the report's "Categories" tab.
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("categories.json")) {
            if (in != null) Files.copy(in, dir.resolve("categories.json"), StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
