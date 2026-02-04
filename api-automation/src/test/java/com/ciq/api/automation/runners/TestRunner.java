package com.ciq.api.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
		glue = {"com.ciq.api.automation.stepdefinitions", "com.ciq.api.automation.hooks"},
        features = "src/test/resources/features",
      	plugin = { "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm","pretty"}
)
public class TestRunner extends AbstractTestNGCucumberTests {
}