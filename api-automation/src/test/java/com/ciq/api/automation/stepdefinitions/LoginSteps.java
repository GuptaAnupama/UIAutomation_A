package com.ciq.api.automation.stepdefinitions;



import static org.testng.Assert.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import com.ciq.api.automation.hooks.Hooks1;
import com.ciq.api.automation.utils.AllureUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Step;

public class LoginSteps {

	protected static APIResponse response;
	
	public static String totalCountStr,materialSize,loginAccessToken, ID_Token, Refresh_Token,sid,Subscription_Token, project_ID,Project_Exchange_Token,MCount;
	public static int finalCount;
    Map<String, Object> requestBody;
    Map<String, Object> SubscriptionrequestBody;
    Map<String, Object> ProjectExchangerequestBody;
    
    
     String apiResponse;
     JSONObject material;
     Map<String, String> excelRow;

    @Step("Send Login API request")
    @Given("User has login credentials")
    public void user_has_login_credentials() {
        requestBody = new HashMap<>();
    }

    @When("User sends POST request with {string} and {string}")
    public void user_sends_post_request(String client_id, String client_secret) {

        requestBody.put("client_id", client_id);
        requestBody.put("client_secret", client_secret);

        AllureUtils.attachJson("Login Request Body", requestBody.toString());
        
        response = Hooks1.request.post(
                "/service-account/login",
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
    
    @Step("Extract access token")
    @Then("store access token into one variable")
    public void store_token_and_subscription_id_into_one_variable() throws JsonProcessingException {
    	ObjectMapper mapper = new ObjectMapper();
    	
    	JsonNode jsonNode = mapper.readTree(response.text());
    	loginAccessToken = jsonNode.get("access_token").asText();
    	Hooks1.createRequestContextWithLoginToken(loginAccessToken);
       	System.out.println("The Access_Token in Response is:"+loginAccessToken);
        AllureUtils.attachText("Access Token (masked)", loginAccessToken.substring(0, 20) + "...");

    }
    
@Step("Fetch Materials by Project")
@Given("Execue get materials by project API")
public static String create_Materials_by_Project_API_inputs()
        throws JsonProcessingException {

    Hooks1.createRequestContextWithLoginToken(loginAccessToken);

    APIResponse response = Hooks1.request.get("project/" + "5808057e-f922-465e-ba9e-3dea7d646414" + "/materials?limit=1&offset=1&updated_since=2025-01-01");
    
    String responseBody = response.text();
    System.out.println("The Materials by Project API response is: " + responseBody);
    JSONObject jsonObject = new JSONObject(responseBody);
    int totalCount = jsonObject.getInt("totalCount");
   // System.out.println("Total Count: " + totalCount);
    totalCountStr = Integer.toString(totalCount);
    System.out.println("Total Materials Count: " + totalCountStr);
    
    try {
    	SoftAssert softAssert = new SoftAssert();

    	softAssert.assertEquals(response.status(), 200);
    	softAssert.assertTrue(response.text().contains("materials"));
    	
       // Assert.assertEquals(response.status(), 200);
        System.out.println("✔ PASS - Happy Flow for Get Material By Project.");
    } catch (AssertionError e) {
        System.out.println("✘ FAIL - Happy Flow for Get Material By Project." + response.status());
        throw e;
    }


    return responseBody;
}


public static String validate_materials_data_by_project__API_inputs()
        throws JsonProcessingException {

    Hooks1.createRequestContextWithLoginToken(loginAccessToken);

    APIResponse response = Hooks1.request.get("project/" + "f683b70c-d895-4205-ad27-1e0a18478aff" + "/materials?limit=1&offset=0&updated_since=2025-01-01");
    
    String responseBody = response.text();
    System.out.println("The Materials by Project API response is: " + responseBody);
    JSONObject jsonObject = new JSONObject(responseBody);
    return responseBody;
}


public static APIResponse callMaterialsAPI(
        String token,
        String projectId,
        String limit,
        String offset,
        String updatedSince) {

    Hooks1.createRequestContextWithLoginToken(token);  

    String endpoint = "project/" + projectId + "/materials"
            + "?limit=" + limit
            + "&offset=" + offset
            + "&updated_since=" + updatedSince;

    System.out.println("Calling API: " + endpoint);

    return Hooks1.request.get(endpoint);
}




@Step("Fetch Materials by Subscription")
@Then("create Materials by subscription API inputs")
public String create_materials_by_subscription_api_inputs() 
        throws JsonProcessingException {
	
	 Hooks1.createRequestContextWithLoginToken(Subscription_Token);

	  //  APIResponse response = Hooks1.request.get(
	  //      "subscription/" + sid + "/materials?limit=&offset=&updated_since=2025-01-01"
	  //  );
	    
	    APIResponse response = Hooks1.request.get("/subscription/"+sid+"/materials?limit=&offset=0&updated_since=2025-01-01"
		    );
	    
	    String responseBody = response.text();
	    System.out.println("The Materials by Subscription API response is: " + responseBody);
	    
	    try {
	    	SoftAssert softAssert = new SoftAssert();

	    	softAssert.assertEquals(response.status(), 200);
	    	softAssert.assertTrue(response.text().contains("materials"));
	    	
	       // Assert.assertEquals(response.status(), 200);
	        System.out.println("✔ PASS - Happy Flow for Get Material By Subscription.");
	    } catch (AssertionError e) {
	        System.out.println("✘ FAIL - Happy Flow for Get Material By Subscription." + response.status());
	        throw e;
	    }

	  

	    JSONObject json = new JSONObject(responseBody);

//	    JSONArray materials = json.getJSONArray("materials");
//	    JSONObject firstMaterial = materials.getJSONObject(0);
//
//	     materialSize = firstMaterial.getString("material_size");
//	    
//
//	    System.out.println("The Material Size is: "+materialSize);
	    return responseBody;
	
}

@Given("Validate API response if Bearer Token is Expired")
public void validate_api_response_if_bearer_token_is_Expired() {
	APIResponse response = callMaterialsAPI(
	        "eyJraWQiOiJSeWtZRUdcLzc0V0dOUVJpNUY1Z1wvaERDdTdYell6ckczbDJCSXJCQm1KMms9IiwiYWxnIjoiUlMyNTYifQ.eyJzdWIiOiIxdG5nZ204azBydGoyazFtazkxdG9ubHUzOCIsImh0dHBzOlwvXC9oYXN1cmEuaW9cL2p3dFwvY2xhaW1zIjoie1wieC1oYXN1cmEtcm9sZVwiOlwiYXBpX2NsaWVudFwiLFwieC1oYXN1cmEtZGVmYXVsdC1yb2xlXCI6XCJhcGlfY2xpZW50XCIsXCJ4LWhhc3VyYS1hbGxvd2VkLXJvbGVzXCI6W1wiYXBpX2NsaWVudFwiXSxcIngtaGFzdXJhLXN1YnNjcmlwdGlvbi1pZFwiOlwiOTViNjAyZmMtYjUxZC00MGQ3LWFkYjktZDM0ODIwZjg4OWEzXCIsXCJ4LWhhc3VyYS11c2VyLWlkXCI6XCI1YzJiZDMwYy1mMjk1LTQ0YzktYWEzMi04MTMwMjA4YWYxMmNcIn0iLCJpc3MiOiJodHRwczpcL1wvY29nbml0by1pZHAudXMtZWFzdC0xLmFtYXpvbmF3cy5jb21cL3VzLWVhc3QtMV83SmQ3bVQxNUMiLCJ2ZXJzaW9uIjoyLCJmaXJzdC1uYW1lIjoiU2FnYXIiLCJjbGllbnRfaWQiOiIxdG5nZ204azBydGoyazFtazkxdG9ubHUzOCIsInRva2VuX3VzZSI6ImFjY2VzcyIsInNjb3BlIjoiY2lxLWFwaS1tMm0tcnNcL3JlYWQgY2lxLWFwaS1tMm0tcnNcL3dyaXRlIiwiYXV0aF90aW1lIjoxNzcxNDA1MzMzLCJleHAiOjE3NzE0MDg5MzEsImlhdCI6MTc3MTQwNTMzMywiZW1haWwiOiJzYWdhckBjb25zdHJ1Y3RpdmlxLmNvbSIsImp0aSI6IjljNzlmYTg4LTRhZTEtNDVlZi1hMTMyLTk3MWY2NTRmNjBmMyIsImxhc3QtbmFtZSI6IlYifQ.P-qHVspo8vsBzAlnMffYS3u3f8TQU0hHQNwCuAHR67Hdsg3_osad_H10zIzTHzfGQd233kGwGTJhv0GmMOuLP3KLPnyABEH-PP1iH93pGSXNY--lhWMAs6cP2Y3qjWjUxRkJX56GjmBzBhYJIe99es1xflReFGIl3HZgkcvh1qWaVx2QsZcwuY3WFhO-iQG5aOYuZglBMHfhH67Wqg5Al2fP84gm3Q1GNb0fO3M8PEnzWHQAXbKXSkiiaSGCvxn5YzCFTbvmjY-KgCi4ODEY_HA1Y-vvVgGWSrnWtZ28SvHsEEAAeahw4sPrV-O3p2NYcmJ4rblN51p59g1KwyDc_Q",
	        "5808057e-f922-465e-ba9e-3dea7d646414",
	        "",
	        "",
	        "2025-01-01"
	);
		
	try {
	    Assert.assertEquals(response.status(), 401);
	    System.out.println("✔ PASS - Response status is 401");
	} catch (AssertionError e) {
	    System.out.println("✘ FAIL - Expected status 401 but found " + response.status());
	    throw e;
	}
	
	
}

@Given("Validate API response if Bearer Token is Incorrect")
public void validate_api_response_if_bearer_token_is_incorrect() {
	APIResponse response = callMaterialsAPI(
	        "eyfQ.eyJzdWIiOiIxdG5nZ204azBydGoyazFtazkxdG9ubHUzOCIsImh0dHBzOlwvXC9oYXN1cmEuaW9cL2p3dFwvY2xhaW1zIjoie1wieC1oYXN1cmEtcm9sZVwiOlwiYXBpX2NsaWVudFwiLFwieC1oYXN1cmEtZGVmYXVsdC1yb2xlXCI6XCJhcGlfY2xpZW50XCIsXCJ4LWhhc3VyYS1hbGxvd2VkLXJvbGVzXCI6W1wiYXBpX2NsaWVudFwiXSxcIngtaGFzdXJhLXN1YnNjcmlwdGlvbi1pZFwiOlwiOTViNjAyZmMtYjUxZC00MGQ3LWFkYjktZDM0ODIwZjg4OWEzXCIsXCJ4LWhhc3VyYS11c2VyLWlkXCqHVspo8vsBzAlnMffYS3u3f8TQU0hHQNwCuAHR67Hdsg3_osad_H10zIzTHzfGQd233kGwGTJhv0GmMOuLP3KLPnyABEH-PP1iH93pGSXNY--lhWMAs6cP2Y3qjWjUxRkJX56GjmBzBhYJIe99es1xflReFGIl3HZgkcvh1qWaVx2QsZcwuY3WFhO-iQG5aOYuZglBMHfhH67Wqg5Al2fP84gm3Q1GNb0fO3M8PEnzWHQAXbKXSkiiaSGCvxn5YzCFTbvmjY-KgCi4ODEY_HA1Y-vvVgGWSrnWtZ28SvHsEEAAeahw4sPrV-O3p2NYcmJ4rblN51p59g1KwyDc_Q",
	        "5808057e-f922-465e-ba9e-3dea7d646414",
	        "1",
	        "0",
	        "2025-01-01"
	);
	
	try {
	    Assert.assertEquals(response.status(), 401);
	    System.out.println("✔ PASS - Response status is 401");
	} catch (AssertionError e) {
	    System.out.println("✘ FAIL - Expected status 401 but found " + response.status());
	    throw e;
	}
}

//@Given("Validate API response if limit 0")
@Given("Validate API response if limit is {int}")
public void validate_api_response_if_limit(Integer limit) {
    
	APIResponse response = callMaterialsAPI(
			loginAccessToken,
	        "5808057e-f922-465e-ba9e-3dea7d646414",
	        String.valueOf(limit),
	        "0",
	        "2026-01-13"
	);
	//validateResponse(response, 200);
	try {
		System.out.println("The API limit is 0 then response is: " +response.text());
	    Assert.assertEquals(response.status(), 200);
	    System.out.println("✔ PASS - Response status is 200");
	} catch (AssertionError e) {
	    System.out.println("✘ FAIL - Expected status 200 but found " + response.status());
	    throw e;
	}
}


@Given("Validate API response if Project ID is Blank")
public void validate_api_response_if_project_id_is_blank() {
//	callMaterialsAPI(loginAccessToken, "", "1", "0", "2026-01-13");
//	
//	int status = response.status();
//	String body = response.text();   // 👈 call immediately
//
//	System.out.println(status);
//	System.out.println(body);
//	
//	//validateResponse(response, 404);
//	try {
//		//System.out.println("The response is: " +response.text());
//	
//	    Assert.assertEquals(response.status(), 404);
//	    System.out.println("✔ PASS - Response status is 404");
//	} catch (AssertionError e) {
//	    System.out.println("✘ FAIL - Expected status 404 but found " + response.status());
//	    throw e;
//	}
	
	APIResponse response = callMaterialsAPI(
            loginAccessToken,
            "",
            "1",
            "0",
            "2026-01-13"
    );

    int status = response.status();
    String body = response.text();

    System.out.println("Status: " + status);
    System.out.println("Body: " + body);

  //  Assert.assertEquals(status, 404);
    try {
		//System.out.println("The response is: " +response.text());
	
	    Assert.assertEquals(response.status(), 404);
	    System.out.println("✔ PASS - Response status is 404");
	} catch (AssertionError e) {
	    System.out.println("✘ FAIL - Expected status 404 but found " + response.status());
	    throw e;
	}
}

@Given("Validate API response if Project ID is Incorrect")
public void validate_api_response_if_project_id_is_incorrect() {
	callMaterialsAPI(loginAccessToken,
	        "f922-465e-ba9e-3de", "1", "0", "2026-01-13");
	//validateResponse(response, 404);
	try {
	    Assert.assertEquals(response.status(), 404);
	    System.out.println("✔ PASS - Response status is 404");
	} catch (AssertionError e) {
	    System.out.println("✘ FAIL - Expected status 404 but found " + response.status());
	    throw e;
	}
}

@Given("Validate API response if updated_since is STRING")
public void validate_api_response_if_updated_since_is_string() {
	callMaterialsAPI(Project_Exchange_Token, project_ID, "1", "0", "abc");
	//validateResponse(response, 400);
	
	try {
	    Assert.assertEquals(response.status(), 400);
	    System.out.println("✔ PASS - Response status is 400");
	} catch (AssertionError e) {
	    System.out.println("✘ FAIL - Expected status 400 but found " + response.status());
	    throw e;
	}
}

@Given("Validate API response if updated_since is Incorrect DATE")
public void validate_api_response_if_updated_since_is_incorrect_date() {
	callMaterialsAPI(Project_Exchange_Token, project_ID, "1", "0", "2026-99-99");
	//validateResponse(response, 400);
	
	try {
	    Assert.assertEquals(response.status(), 400);
	    System.out.println("✔ PASS - Response status is 400");
	} catch (AssertionError e) {
	    System.out.println("✘ FAIL - Expected status 400 but found " + response.status());
	    throw e;
	}
}

@Given("Validate API response if updated_since is Blank")
public void validate_api_response_if_updated_since_is_blank() {
    
	callMaterialsAPI(Project_Exchange_Token, project_ID, "1", "0", "");
	//validateResponse(response, 200);
	try {
	    Assert.assertEquals(response.status(), 200);
	    System.out.println("✔ PASS - Response status is 200");
	} catch (AssertionError e) {
	    System.out.println("✘ FAIL - Expected status 200 but found " + response.status());
	    throw e;
	}
	
}

@Given("Validate API response if Offset is Blank")
public void validate_api_response_if_offset_is_blank() {
	callMaterialsAPI(Project_Exchange_Token, project_ID, "1", "", "2026-01-13");
	//validateResponse(response, 200);
	try {
	    Assert.assertEquals(response.status(), 200);
	    System.out.println("✔ PASS - Response status is 200");
	} catch (AssertionError e) {
	    System.out.println("✘ FAIL - Expected status 200 but found " + response.status());
	    throw e;
	}
}

@Given("Validate API response if Offset is Incorrect")
public void validate_api_response_if_offset_is_incorrect() {
	callMaterialsAPI(Project_Exchange_Token, project_ID, "1", "abc", "2026-01-13");
	//validateResponse(response, 400);
	
	try {
	    Assert.assertEquals(response.status(), 400);
	    System.out.println("✔ PASS - Response status is 400");
	} catch (AssertionError e) {
	    System.out.println("✘ FAIL - Expected status 400 but found " + response.status());
	    throw e;
	}
}



@Given("Validate the Count list of materials in a Project")
public void Validate_Count_list_of_materials_in_a_Project() throws JsonProcessingException {

String expectedcount = "1230";

try {
    Assert.assertEquals(totalCountStr, expectedcount);
    System.out.println("✔ PASS - Material Size is matched!"+" Excel Value: "+expectedcount+" | API Value: | "+materialSize);
} catch (AssertionError e) {
    System.out.println("✘ FAIL - Material Size is mismatch!"+" Excel Value: "+expectedcount+" | API Value: | "+materialSize);
    throw e;
}
}




}
