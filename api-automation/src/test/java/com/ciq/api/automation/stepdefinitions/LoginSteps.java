package com.ciq.api.automation.stepdefinitions;



import com.ciq.api.automation.hooks.Hooks;
import com.ciq.api.automation.hooks.Hooks1;
import com.ciq.api.automation.utils.AllureUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import io.cucumber.java.en.*;
import io.qameta.allure.Step;

import static org.testng.Assert.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.testng.Assert;

public class LoginSteps {

	APIResponse response;
	
	public static String loginAccessToken, ID_Token, Refresh_Token,sid,Subscription_Token, project_ID,Project_Exchange_Token,MCount;
	public static int finalCount;
    Map<String, Object> requestBody;
    Map<String, Object> SubscriptionrequestBody;
    Map<String, Object> ProjectExchangerequestBody;

    @Step("Send Login API request")
    @Given("User has login credentials")
    public void user_has_login_credentials() {
        requestBody = new HashMap<>();
    }

    @When("User sends POST request with {string} and {string}")
    public void user_sends_post_request(String email, String password) {

        requestBody.put("email", email);
        requestBody.put("password", password);

        AllureUtils.attachJson("Login Request Body", requestBody.toString());
        
        response = Hooks1.request.post(
                "/login",
                RequestOptions.create().setData(requestBody)
        );

        System.out.println("Login Request Body: " + requestBody);
        System.out.println("Response: " + response.text());
        AllureUtils.attachJson("Login API Response", response.text());
        AllureUtils.attachText("Login API Status Code", String.valueOf(response.status()));
      
    }

    @Then("API should return status code 200")
    public void api_should_return_status_code_200() {
        assertEquals(response.status(), 200);
    }
    
    @Step("Extract login tokens and subscription id")
    @Then("store token and Subscription ID into one variable")
    public void store_token_and_subscription_id_into_one_variable()   throws JsonProcessingException  {
    	ObjectMapper mapper = new ObjectMapper();
    	
    	JsonNode jsonNode = mapper.readTree(response.text());
    	loginAccessToken = jsonNode.get("access_token").asText();
    	
    	 ID_Token = jsonNode.get("id_token").asText();
    	 Refresh_Token = jsonNode.get("refresh_token").asText();
    	 sid = jsonNode.get("associated_subscriptions")
    	            .get(0)
    	            .get("id")
    	            .asText();
    	
    	
    	System.out.println("The ID_Token in Response is:"+ID_Token);
    	System.out.println("The Refresh_Token in Response is:"+Refresh_Token);
    	System.out.println("Subscription ID is: " + sid);
    	
    	AllureUtils.attachText("Subscription ID", sid);
        AllureUtils.attachText("Access Token (masked)", loginAccessToken.substring(0, 20) + "...");

    }
    
    @Given("create Subscription Exchange API inputs")
	public void create_subscription_exchange_api_inputs() {

		SubscriptionrequestBody = new HashMap<>();
		SubscriptionrequestBody.put("subscription_id", sid);
		SubscriptionrequestBody.put("id_token", ID_Token);
		SubscriptionrequestBody.put("refresh_token", Refresh_Token);
		System.out.println("\n Subscription Exchange API REQUEST BODY = \n" + SubscriptionrequestBody);

	}

    @Step("Execute Subscription Exchange API")
	@Given("Execute the Subscription Exchange API")
	public void execute_the_subscription_exchange_api() {

		//System.out.println("\n Before Subscription Exchange API execution the Token is :\n" + ID_token);

    	 AllureUtils.attachJson(
    	            "Subscription Exchange Request",
    	            SubscriptionrequestBody.toString()
    	    );
    	
		response = Hooks1.request.post(
                "/subscription-exchange",
                RequestOptions.create().setData(SubscriptionrequestBody)
        );
		

		 AllureUtils.attachJson("Subscription Exchange Response", response.text());

	}

	@Then("Subscription Exchange API should return status code {int}")
	public void subscription_exchange_api_should_return_status_code(Integer int1) throws JsonProcessingException {

		ObjectMapper mapper = new ObjectMapper();
    	JsonNode jsonNode = mapper.readTree(response.text());

    	 Subscription_Token = jsonNode.get("token").asText();
    	 
    	 System.out.println("Subscription Token Is:"+Subscription_Token);

	}
	
	@Step("Fetch Projects")
	@Given("create project API inputs")
	public void create_project_api_inputs() throws JsonProcessingException{

		//createRequestContextWithLoginToken
		
		Hooks1.createRequestContextWithLoginToken(Subscription_Token);
		
	//	Hooks1.createRequestContext(Subscription_Token);
		
		response = Hooks1.request.get("/projects");
		
		AllureUtils.attachJson("Projects API Response", response.text());

		System.out.println("Response: " + response.text());
		ObjectMapper mapper = new ObjectMapper();
		JsonNode jsonNode = mapper.readTree(response.text());
		project_ID = jsonNode.get("projects")
 	            .get(44)
 	            .get("id")
 	            .asText();
		System.out.println("The Project ID is:"+project_ID);
		
		AllureUtils.attachText("Project ID", project_ID);

	}

	@Given("Execute the project API")
	public void execute_the_project_api()  {
		
		
		
		

	}

	@Then("Project API should return status code {int}")
	public void project_api_should_return_status_code(Integer int1) {
		
 	
 	
 	//System.out.println("The project_ID in Response is:"+project_ID);
		
	//	project_ID = response.jsonPath().getString("projects[0].id");
		//System.out.println("Project ID is: " + project_ID);

	}
	

@Given("create Project Exchange API inputs")
public void create_project_exchange_api_inputs() throws JsonProcessingException {
	
	ProjectExchangerequestBody = new HashMap<>();
	ProjectExchangerequestBody.put("project_id",project_ID);
	ProjectExchangerequestBody.put("id_token", ID_Token);
	ProjectExchangerequestBody.put("refresh_token", Refresh_Token);
	ProjectExchangerequestBody.put("dynamic_permission", "true");
	
	System.out.println("\n Project Exchange API REQUEST BODY = \n" + ProjectExchangerequestBody);
	
	response = Hooks1.request.post(
            "/project-exchange",
            RequestOptions.create().setData(ProjectExchangerequestBody)
    );
System.out.println("The Project Exchange API response is: "+response.text());

ObjectMapper mapper = new ObjectMapper();
JsonNode jsonNode = mapper.readTree(response.text());

Project_Exchange_Token = jsonNode.get("token").asText();
 
 System.out.println(" The Project Exchange Token Is:"+Project_Exchange_Token);

    
}

@Step("Fetch Materials by Project")
@Given("create Materials by Project API inputs")
public void create_Materials_by_Project_API_inputs() throws JsonProcessingException {
	

	Hooks1.createRequestContextWithLoginToken(Project_Exchange_Token);
	response = Hooks1.request.get("project/"+project_ID+"/materials?limit=&offset=&updated_since=2026-01-13");
	System.out.println("The Materials by Project API response is: "+response.text());
	
	ObjectMapper mapper = new ObjectMapper();
	JsonNode jsonNode = mapper.readTree(response.text());
	 MCount = jsonNode.get("totalCount").asText();
	System.out.println("Materials Count Updated after 13 Jan: "+MCount);
	 finalCount = Integer.parseInt(MCount);
	 AllureUtils.attachJson("Materials API Response", response.text());
	    AllureUtils.attachText("Materials API Status", String.valueOf(response.status()));


}

@Given("Validate the Count list of materials in a Project")
public void Validate_Count_list_of_materials_in_a_Project() throws JsonProcessingException {
	
int expectedcount = 14;
if(expectedcount == finalCount )
{
	System.out.println("The Expected and Actual Count is Matched");

}else
{
	System.out.println("The Expected and Actual Count isn't  Matching");
}


	
    
}

}
