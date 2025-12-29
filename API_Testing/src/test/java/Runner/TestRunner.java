package Runner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = "C:\\Users\\admin\\eclipse-workspace\\API_Testing\\src\\test\\java\\Features\\GetMaterialAPI.feature",
    		glue = {"StepDefinition"},
    monochrome = true
    //plugin = {"pretty"}
)

public class TestRunner {

}
