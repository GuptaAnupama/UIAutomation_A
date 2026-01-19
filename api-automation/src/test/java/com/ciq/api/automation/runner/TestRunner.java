package com.ciq.api.automation.runner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = "C:\\Users\\admin\\eclipse-workspace\\API_Testing\\src\\test\\java\\com.ciq.api.automation.features\\GetMaterialAPI.feature",
    		glue = {"com.ciq.api.automation.stepdefinition"},
    monochrome = true
    //plugin = {"pretty"}
)

public class TestRunner {

}
