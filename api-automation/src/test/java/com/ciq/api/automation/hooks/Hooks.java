package com.ciq.api.automation.hooks;

import java.util.Map;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.qameta.allure.Allure;

public class Hooks {

	 public static Playwright playwright;
	    public static APIRequestContext request;

	    @Before
	    public void setup() {
	        Allure.step("Initialize Playwright & APIRequestContext");

	        // ✅ Create Playwright ONCE per scenario
	        if (playwright == null) {
	            playwright = Playwright.create();
	        }

	        createRequestContextWithLoginToken(null);

	        Allure.addAttachment(
	                "API Base URL",
	                "text/plain",
	                "https://public-perf-api.constructiviq.com"
	        );
	    }

	    public static synchronized void createRequestContextWithLoginToken(String token) {

	        // ✅ Dispose ONLY request context
	        if (request != null) {
	            try {
	                request.dispose();
	            } catch (PlaywrightException ignored) {
	                // Prevent "connection closed" crashes
	            }
	        }

	        request = playwright.request().newContext(
	                new APIRequest.NewContextOptions()
	                        .setBaseURL("https://public-perf-api.constructiviq.com")
	                        .setExtraHTTPHeaders(
	                                token == null || token.isEmpty()
	                                        ? Map.of("Content-Type", "application/json", "x-api-key", "E6dasu6q2v4zjP1XoLzhDkNU4IObNd5RlJaD3990"
	                                        		)
	                                       		
	                                        		
	                                        : Map.of(
	                                            "Content-Type", "application/json",
	                                            "Authorization", "Bearer " + token,
	                                            "x-api-key","E6dasu6q2v4zjP1XoLzhDkNU4IObNd5RlJaD3990"
	                                            
	                                        )
	                        )
	        );

	        Allure.step(
	                token == null
	                        ? "APIRequestContext created WITHOUT token"
	                        : "APIRequestContext created WITH Authorization token"
	        );
	    }

	    @After
	    public void tearDown() {
	        Allure.step("Closing APIRequestContext & Playwright");

	        if (request != null) {
	            try {
	                request.dispose();
	            } catch (PlaywrightException ignored) {}
	            request = null;
	        }

	        if (playwright != null) {
	            try {
	                playwright.close();
	            } catch (PlaywrightException ignored) {}
	            playwright = null;
	        }
	    }
}