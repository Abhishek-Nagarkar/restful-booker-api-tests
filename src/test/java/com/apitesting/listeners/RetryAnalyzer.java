package com.apitesting.listeners;

import com.apitesting.config.Config;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a failed test up to retry.max times (1 on the public API, 0 locally).
 * TestNG creates one analyzer per test method, so the counter is per test.
 * Retries hide flakiness, so the report still shows each retried attempt.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempts = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempts < Config.maxRetries()) {
            attempts++;
            System.out.printf("Retrying %s (attempt %d of %d)%n",
                    result.getMethod().getMethodName(), attempts, Config.maxRetries());
            return true;
        }
        return false;
    }
}
