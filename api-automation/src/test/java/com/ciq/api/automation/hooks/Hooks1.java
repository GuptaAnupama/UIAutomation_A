package com.ciq.api.automation.hooks;

import java.util.Map;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;

import io.cucumber.java.After;
import io.cucumber.java.Before;

public class Hooks1 {

    public static Playwright playwright;
    public static APIRequestContext request;

    private static final String BASE_URL = "https://public-qa-api.constructiviq.com";
    private static final String API_KEY = "ThtazZcbPOmGxk9g7d0C347I5dHNBqq4sKGPH9k2";

    @Before
    public void setup() {

        // Create Playwright once
        if (playwright == null) {
            playwright = Playwright.create();
        }

        // Always create fresh request context per scenario
        request = playwright.request().newContext(
                new APIRequest.NewContextOptions()
                        .setBaseURL(BASE_URL)
                        .setIgnoreHTTPSErrors(true) 
                        .setExtraHTTPHeaders(
                                Map.of(
                                        "Content-Type", "application/json",
                                        "x-api-key", API_KEY
                                )
                        )
        );
    }

    // Recreate context WITH Authorization token
    public static synchronized void createRequestContextWithLoginToken(String token) {

        if (request != null) {
            try {
                request.dispose();
            } catch (PlaywrightException ignored) {}
        }

        request = playwright.request().newContext(
                new APIRequest.NewContextOptions()
                        .setBaseURL(BASE_URL)
                        .setExtraHTTPHeaders(
                                Map.of(
                                        "Content-Type", "application/json",
                                        "Authorization", "Bearer " + token,
                                        "x-api-key", API_KEY
                                )
                        )
        );
    }

    @After
    public void tearDown() {
        if (request != null) {
            try {
                request.dispose();
            } catch (PlaywrightException ignored) {}
            request = null;
        }
    }
}

