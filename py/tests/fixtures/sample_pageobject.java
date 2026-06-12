package com.ciq.ui.automation.pageobjects;

public class SamplePage extends BasePage {

    public SamplePage clickLogin() {
        doClick("//button[@id='login']", "Login button");
        ExtentLogger.pass("Clicked Login button", true);
        return this;
    }

    public String getWelcomeText() {
        String text = getText("//h1[@class='welcome']");
        ExtentLogger.pass("Read welcome text: " + text, true);
        return text;
    }
}
