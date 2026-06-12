package com.ciq.ui.automation.testcases;

import java.util.Map;
import org.testng.annotations.BeforeMethod;
import com.ciq.ui.automation.pageobjects.LoginPage;

/**
 * Parent class for tests that require an authenticated session.
 * Logs in after BaseTest.setUp has initialized Playwright + page.
 * Pre-login tests (e.g. LoginPageTest) keep extending BaseTest directly.
 */
public class AuthenticatedBaseTest extends BaseTest {

    @SuppressWarnings("unchecked")
    @BeforeMethod(dependsOnMethods = "setUp", alwaysRun = true)
    protected void doLogin(Object[] data) {
        if (data == null || data.length == 0) return;
        Map<String, String> map = (Map<String, String>) data[0];
        new LoginPage()
            .doLogin(map.get("Username"), map.get("Password"), map.get("Subscription"))
            .clickContinueBtn();
    }
}
