package StepDefinition;

import io.cucumber.java.en.*;
import org.apache.poi.ss.usermodel.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.http.ContentType;
import io.cucumber.java.en.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class GetMaterialAPI {
	static String ID_token,REFRESH_token, subscription_token, ProjectExchange_token, project_ID;
	static String sid;

	HashMap<String, String> requestBody;
	HashMap HealthrequestBody;
	HashMap<String, String> SubscriptionrequestBody;
	HashMap<String, String> ProjectExchangerequestBody;
	HashMap<String, String> MaterialsByProjectsBody;

	Response response;
	
	String email;
    String password;
    int expectedStatus;

	@Given("User has login credentials")
	public void user_has_login_credentials() {
		requestBody = new HashMap<>();
	}

	@When("User sends POST request with {string} and {string}")
	public void user_sends_post_request(String email, String password) {

		requestBody.put("email", email);
		requestBody.put("password", password);

		response = RestAssured.given().baseUri("https://public-qa-api.constructiviq.com").body(requestBody)
				.post("/login");

		System.out.println("\n Login API REQUEST BODY = \n" + requestBody);
	}

	@Then("API should return status code 200")
	public void api_should_return_status_code_200() {

		System.out.println("\n Login API Response:\n" + response.asString());

		// System.out.println("\n The Respose is: "+response);
		// response.then().statusCode(200);
	}

	@And("store token and Subscription ID into one variable")
	public void store_token_into_one_variable() throws Exception {

		ID_token = response.jsonPath().getString("id_token");

		System.out.println("The ID_token is: " + ID_token);
		
		REFRESH_token = response.jsonPath().getString("refresh_token");

		System.out.println("The REFRESH_token is: " + REFRESH_token);

		sid = response.jsonPath().getString("associated_subscriptions[0].id");
		System.out.println("Subscription ID is: " + sid);

		// System.out.println("Subscription ID: "+sid);
		// System.out.println("\n The Respose is: "+response);
		// response.then().statusCode(200);
	}

	@And("create Health API inputs")
	public void create_Health_API_inputs() {
		HealthrequestBody = new HashMap<>();
		// Map<String, Object> requestBody = new HashMap<>();

		HealthrequestBody.put("feature_type", "MATERIALS");

		List<Map<String, Object>> featureInstances = new ArrayList<>();

		Map<String, Object> instance = new HashMap<>();
		instance.put("extraction_data_id", "9dff28b9-086b-4968-9fe6-469cf7cee35e");
		instance.put("title", "New Test Material3");

		featureInstances.add(instance);

		HealthrequestBody.put("feature_instances", featureInstances);

		System.out.println("\n Helth API REQUEST BODY =\n " + HealthrequestBody);

	}

	@And("Execute the health API")
	public void Execute_the_health_API() {

		System.out.println("\n Before Helth API execution Token is :" + ID_token);

		response = RestAssured.given().baseUri("https://public-qa-api.constructiviq.com")
				.header("Authorization", "Bearer " + ID_token).body(HealthrequestBody).get("/health");
	}

	@Then("Health API should return status code {int}")
	public void health_api_should_return_status_code(Integer int1) {

		System.out.println("\n Health API Response:  \n" + response.asString());

	}

	@Given("create Subscription Exchange API inputs")
	public void create_subscription_exchange_api_inputs() {

		SubscriptionrequestBody = new HashMap<>();
		// Map<String, String> SubscriptionrequestBody = new HashMap<>();
		// JSONObject request = new JSONObject();

		System.out.println("\n The Subscription ID used for Subscription Exchange API inputs: \n" + sid);

		SubscriptionrequestBody.put("subscription_id", sid);
		SubscriptionrequestBody.put("id_token", ID_token);
		SubscriptionrequestBody.put("refresh_token", REFRESH_token);
		System.out.println("\n Subscription Exchange API REQUEST BODY = \n" + SubscriptionrequestBody);

	}

	@Given("Execute the Subscription Exchange API")
	public void execute_the_subscription_exchange_api() {

		//System.out.println("\n Before Subscription Exchange API execution the Token is :\n" + ID_token);


		response = RestAssured.given()
				.header("Content-Type", "application/json").body(SubscriptionrequestBody).when()
				.post("https://public-qa-api.constructiviq.com/subscription-exchange").then().extract().response();

	}

	@Then("Subscription Exchange API should return status code {int}")
	public void subscription_exchange_api_should_return_status_code(Integer int1) {

		System.out.println("\n Subscription Exchange API Response: \n" + response.asString());

		subscription_token = response.jsonPath().getString("token");

		System.out.println("The Subscription Token is: " + subscription_token);

	}

	@Given("create project API inputs")
	public void create_project_api_inputs() {

		System.out.println("\n No Body Parameter in Project API");

		

	}

	@Given("Execute the project API")
	public void execute_the_project_api() {

		System.out.println("\n Before Project API execution Token is :" + subscription_token);
		response = RestAssured.given().baseUri("https://public-qa-api.constructiviq.com")
				.header("Authorization", "Bearer " + subscription_token).get("/projects");
		
		project_ID = response.jsonPath().getString("projects[0].id");
		System.out.println("Project ID is: " + project_ID);

	}

	@Then("Project API should return status code {int}")
	public void project_api_should_return_status_code(Integer int1) {

		System.out.println("\n Project API Response: \n" + response.asString());

	}

	@Given("create Project Exchange API inputs")
	public void create_project_exchange_api_inputs() {
		
	//	project_ID = response.jsonPath().getString("projects[0].id");
	//	System.out.println("Project ID is: " + project_ID);
		//project_ID = response.jsonPath().getString("id");
		
		
		
		
		ProjectExchangerequestBody = new HashMap<>();

		ProjectExchangerequestBody.put("project_id", project_ID);
		ProjectExchangerequestBody.put("id_token", ID_token);
		ProjectExchangerequestBody.put("refresh_token", REFRESH_token);

		
		System.out.println("\n Request Body for ProjectExchange API: \n" + ProjectExchangerequestBody);

	}

	@Given("Execute the Project Exchange API")
	public void execute_the_project_exchange_api() {

		System.out.println("\n Before Project API execution Token is :" + ID_token);
		response = RestAssured.given()
				.header("Content-Type", "application/json").body(ProjectExchangerequestBody).when()
				.post("https://public-qa-api.constructiviq.com/project-exchange").then().extract().response();

	}

	@Then("Project Exchange API should return status code {int}")
	public void project_exchange_api_should_return_status_code(Integer int1) {

		System.out.println("\n Project Excahneg API Response: \n" + response.asString());
		
		ProjectExchange_token = response.jsonPath().getString("token");

		System.out.println("The Project Exchange Token is: " + ProjectExchange_token);

	}

	@Given("create Materials by Project API inputs")
	public void create_materials_by_project_api_inputs() {
		
		System.out.println("\n No Body Parameter in Materials by Project API");
		

		

	}

	@Given("Execute the Materials by Project API")
	public void execute_the_materials_by_project_api() {
		
		System.out.println("\n Before Materials by Project API execution Token is :" + ProjectExchange_token);
		response = RestAssured.given().header("Authorization", "Bearer " + ProjectExchange_token)
				.header("Content-Type", "application/json")
				.when()
				.get("https://public-qa-api.constructiviq.com/project/"+project_ID+"/materials?limit=25&offset=&updated_since=2025-10-01").then().extract().response();

	}

	@Then("Materials by Project API should return status code {int}")
	public void materials_by_project_api_should_return_status_code(Integer int1) {
		
		System.out.println("\n Materials by Project API Response: \n" + response.asString());

	}

	@Given("create Materials by Subscription API inputs")
	public void create_materials_by_subscription_api_inputs() {

		System.out.println("\n No Body Parameter in Materials by Subscription API");
		
	}

	@Given("Execute the Materials by Subscription API")
	public void execute_the_materials_by_subscription_api() {
		
		System.out.println("\n Before Materials by Project API execution Token is :" + ProjectExchange_token);
		response = RestAssured.given().header("Authorization", "Bearer " + subscription_token)
				.header("Content-Type", "application/json")
				.when()
				.get("https://public-qa-api.constructiviq.com/subscription/"+sid+"/materials?limit=25&offset=0&updated_since=2025-10-06").then().extract().response();


	}

	@Then("Materials by Subscription API should return status code {int}")
	public void materials_by_subscription_api_should_return_status_code(Integer int1) {

		System.out.println("\n Materials by Subscription API Response: \n" + response.asString());
		
	}
	
	
	@Given("user prepares login request with {string}")
	public void user_prepares_login_request_with(String rowNumber) {
		
		 int row = Integer.parseInt(rowNumber);

	        email = ReadExcel.getCellData(row, 0);
	        password = ReadExcel.getCellData(row, 1);
	        expectedStatus = (int) Double.parseDouble(
	        		ReadExcel.getCellData(row, 2));

	}

	@When("user calls login API")
	public void user_calls_login_api() {
	    
		
		response =
		RestAssured.given().baseUri("https://public-qa-api.constructiviq.com")
        .header("Content-Type", "application/json")
        .body("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}")
     //   System.out.println("\n Request is = \n");
        .log().body()
    .when()
        .post("/login");
		
	
System.out.println("\n Response is:\n" );
response.then().log().all();
	}

	@Then("user validates status code")
	public void user_validates_status_code() {
		
		response.then().statusCode(expectedStatus);
	}

}
