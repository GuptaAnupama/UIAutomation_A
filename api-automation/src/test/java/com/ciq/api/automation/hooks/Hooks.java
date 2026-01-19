package com.ciq.api.automation.hooks;

import com.microsoft.playwright.*;
import io.cucumber.java.After;
import io.cucumber.java.Before;

import java.util.Map;

public class Hooks {

    public static Playwright playwright;
    public static APIRequestContext request;

    @Before
    public void setup() {
        playwright = Playwright.create();

        request = playwright.request().newContext(
                new APIRequest.NewContextOptions()
                        .setBaseURL("https://public-qa-api.constructiviq.com")
                        .setExtraHTTPHeaders(Map.of(
                                "Content-Type", "application/json"
                        ))
        );

        System.out.println("✅ APIRequestContext initialized");
    }

    @After
    public void tearDown() {
        request.dispose();
        playwright.close();
    }
}