package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"stepdefinitions", "hooks"},
        plugin = { "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm","pretty"}
)
public class TestRunner extends AbstractTestNGCucumberTests {
}