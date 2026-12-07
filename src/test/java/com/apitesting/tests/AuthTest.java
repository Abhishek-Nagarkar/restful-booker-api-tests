package com.apitesting.tests;

import com.apitesting.config.Config;
import com.apitesting.models.AuthRequest;
import io.qameta.allure.*;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

@Epic("Restful-Booker API")
@Feature("Authentication")
public class AuthTest extends BaseTest {

    @Story("Login")
    @Severity(SeverityLevel.BLOCKER)
    @Test(groups = {"smoke"}, description = "Valid credentials return a token")
    public void validCredentialsReturnToken() {
        authClient.createToken(new AuthRequest(Config.username(), Config.password()))
                .then()
                .statusCode(200)
                .body("token", not(emptyOrNullString()))
                .body("reason", nullValue());
    }

    @DataProvider(name = "badCredentials")
    public Object[][] badCredentials() {
        return new Object[][]{
                {"admin", "wrong-password"},
                {"not-a-user", "password123"},
                {"", ""},
        };
    }

    /*
     * Restful-Booker answers bad credentials with 200 OK + {"reason":"Bad credentials"}.
     * A well-designed API would return 401. We assert the real behaviour and record the
     * gap in the README "Findings" section — that is exactly what a tester should do.
     */
    @Story("Login")
    @Severity(SeverityLevel.CRITICAL)
    @Test(groups = {"regression"}, dataProvider = "badCredentials",
          description = "Invalid credentials never return a token")
    public void invalidCredentialsAreRejected(String user, String pass) {
        authClient.createToken(new AuthRequest(user, pass))
                .then()
                .statusCode(200)
                .body("reason", equalTo("Bad credentials"))
                .body("token", nullValue());
    }
}
