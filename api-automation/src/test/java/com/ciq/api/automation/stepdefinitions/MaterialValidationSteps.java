 package com.ciq.api.automation.stepdefinitions;

import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.Assert;

import com.ciq.api.automation.utils.ExcelUtil;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

public class MaterialValidationSteps {

    private JSONObject material;
    private Map<String, String> excelRow;
    
    
    static String expected_Material_ID,actual_Material_ID;

    @Given("user calls Materials by Project API to retrive Material ID")
    public void user_calls_materials_api_to_retrive_Material_ID() throws Exception {

        // Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	//System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		//ExcelUtil.readExcel("src/test/resources/data/Material_data.xlsx");
        		ExcelUtil.readExcel("data/Material_data.xlsx");

        excelRow = excelData.get(0);
        
    }
    
    @Then("validate Material ID with excel")
    public void validate_Material_ID() {

     //   String expected = excelRow.get("Field_Key");
        String expected_Material_ID = excelRow.get("Expected_Value");

        System.out.println("The Material ID from Excel is:"+expected_Material_ID);
        String actual_Material_ID = material.getString("id");

      //  Assert.assertEquals(actual_Material_ID, expected_Material_ID, "Material ID mismatch");
        
        try {
            Assert.assertEquals(actual_Material_ID, expected_Material_ID);
            System.out.println("✔ PASS - Material ID matched"+" Excel Value: "+expected_Material_ID+" API Value: "+actual_Material_ID);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Material ID mismatch"+" Excel Value: "+expected_Material_ID+" API Value: "+actual_Material_ID);
            throw e;
        }
    }

    @Given("user calls Materials by Project API to retrive actual float")
    public void user_calls_materials_api_to_retrive_actual_float() throws Exception {

        // Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	//System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(1);
        
    }
    
    
   


    @Then("validate material actual float with excel")
    public void validate_material_actual_float() {

        String expected_Actual_Float = excelRow.get("Expected_Value");

        String actual_Actual_Float = String.valueOf(material.get("actual_float"));
        
        try {
            Assert.assertEquals(actual_Actual_Float, expected_Actual_Float);
            System.out.println("✔ PASS - Actual Float matched"+" Excel Value: "+expected_Actual_Float+" API Value: "+actual_Actual_Float);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Actual Float mismatch"+" Excel Value: "+expected_Actual_Float+" API Value: "+actual_Actual_Float);
            throw e;
        }
        
    }
    
    @Given("user calls Materials by Project API to retrive Material is deleted")
    public void user_calls_materials_by_project_api_to_retrive_material_is_deleted() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	//System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(2);
    }
    @Then("validate Material is deleted with excel")
    public void validate_material_is_deleted_with_excel() {
    	 String expected_Material_is_deleted = excelRow.get("Expected_Value");

         String actual_Material_is_deleted = String.valueOf(material.get("deleted"));
         
         try {
             Assert.assertEquals(actual_Material_is_deleted, expected_Material_is_deleted);
             System.out.println("✔ PASS - Material is deleted matched"+" Excel Value: "+expected_Material_is_deleted+" API Value: "+actual_Material_is_deleted);
         } catch (AssertionError e) {
             System.out.println("✘ FAIL - Material is deleted mismatch"+" Excel Value: "+expected_Material_is_deleted+" API Value: "+actual_Material_is_deleted);
             throw e;
         }
    }  
    
    @Given("user calls Materials by Project API to retrive due date for Material")
    public void user_calls_materials_by_project_api_to_retrive_due_date_for_material() throws Exception {
        
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	//System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(3);
    }
    @Then("validate due date for Material with excel")
    public void validate_due_date_for_material_with_excel() {
    	String expected_due_date_for_Material = excelRow.get("Expected_Value");

        String actual_due_date_for_Material = String.valueOf(material.get("due_date"));
        
        try {
            Assert.assertEquals(actual_due_date_for_Material, expected_due_date_for_Material);
            System.out.println("✔ PASS - due date for Material matched"+" Excel Value: "+expected_due_date_for_Material+" API Value: "+actual_due_date_for_Material);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - due date for Material mismatch"+" Excel Value: "+expected_due_date_for_Material+" API Value: "+actual_due_date_for_Material);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive final deadline date")
    public void user_calls_materials_by_project_api_to_retrive_final_deadline_date() throws Exception {
       
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	//System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(4);
    } 
    
    @Then("validate final deadline date with excel")
    public void validate_final_deadline_date_with_excel() {
       
    	String expected_final_deadline_date = excelRow.get("Expected_Value");

        String actual_final_deadline_date = String.valueOf(material.get("final_deadline_date"));
        
        try {
            Assert.assertEquals(actual_final_deadline_date, expected_final_deadline_date);
            System.out.println("✔ PASS - final deadline date matched"+" Excel Value: "+expected_final_deadline_date+" API Value: "+actual_final_deadline_date);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - final deadline date mismatch"+" Excel Value: "+expected_final_deadline_date+" API Value: "+actual_final_deadline_date);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive last_updated")
    public void user_calls_materials_by_project_api_to_retrive_last_updated() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	//System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData = ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(5);
    }
    @Then("validate last_updated with excel")
    public void validate_last_updated_with_excel() {
    	
    	String expected_last_updated = excelRow.get("Expected_Value");

        String actual_last_updated = String.valueOf(material.get("last_updated"));
        
        try {
            Assert.assertEquals(actual_last_updated,expected_last_updated);
            System.out.println("✔ PASS - last_updated matched"+" Excel Value: "+expected_last_updated+" API Value: "+actual_last_updated);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - last_updated mismatch"+" Excel Value: "+expected_last_updated+" API Value: "+actual_last_updated);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Activity Name")
    public void user_calls_materials_by_project_api_to_retrive_activity_name() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	//System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);
        //JSONArray linkedActivities = material.getJSONArray("linked_activities");

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(6);
    }
    
    @Then("validate Activity Name with excel")
    public void validate_activity_name_with_excel() {
    	
    	JSONArray linkedActivities = material.getJSONArray("linked_activities");
    	String expected_Activity_Name = excelRow.get("Expected_Value");

       // String actual_Activity_Name = String.valueOf(material.get("linked_activities[0].name"));
    	String actual_Activity_Name = String.valueOf(linkedActivities.getJSONObject(0).getString("name"));
    	
    	
        try {
            Assert.assertEquals(actual_Activity_Name, expected_Activity_Name);
            System.out.println("✔ PASS - Activity Name matched"+" Excel Value: "+expected_Activity_Name+" API Value: "+actual_Activity_Name);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Activity Name mismatch"+" Excel Value: "+expected_Activity_Name+" API Value: "+actual_Activity_Name);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Activity Number")
    public void user_calls_materials_by_project_api_to_retrive_activity_number() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	//System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(7);
    }
    @Then("validate Activity Number with excel")
    public void validate_activity_number_with_excel() {

    	JSONArray linkedActivities = material.getJSONArray("linked_activities");
    	String expected_Activity_Number = excelRow.get("Expected_Value");

        String actual_Activity_Number = String.valueOf(linkedActivities.getJSONObject(0).getString("number"));
        
        try {
            Assert.assertEquals(actual_Activity_Number, expected_Activity_Number);
            System.out.println("✔ PASS - Activity Number matched"+" Excel Value: "+expected_Activity_Number+" API Value: "+actual_Activity_Number);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Activity Number mismatch"+" Excel Value: "+expected_Activity_Number+" API Value: "+actual_Activity_Number);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Activity End Date")
    public void user_calls_materials_by_project_api_to_retrive_activity_end_date() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(8);
    }
    @Then("validate Activity End Date with excel")
    public void validate_activity_end_date_with_excel() {
    	
    	JSONArray linkedActivities = material.getJSONArray("linked_activities");
    	String expected_activity_end_date = excelRow.get("Expected_Value");

        String actual_activity_end_date = String.valueOf(linkedActivities.getJSONObject(0).getString("end_date"));
        
        try {
            Assert.assertEquals(actual_activity_end_date, expected_activity_end_date);
            System.out.println("✔ PASS - Activity End Date matched"+" Excel Value: "+expected_activity_end_date+" API Value: "+actual_activity_end_date);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Activity End Date mismatch"+" Excel Value: "+expected_activity_end_date+" API Value: "+actual_activity_end_date);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Linked Activity Start Date")
    public void user_calls_materials_by_project_api_to_retrive_linked_activity_start_date() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	//System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(9);
    }
    @Then("validate Linked Activity Start Date with excel")
    public void validate_linked_activity_start_date_with_excel() {
    	
    	JSONArray linkedActivities = material.getJSONArray("linked_activities");
    	String expected_activity_start_date = excelRow.get("Expected_Value");

        String actual_activity_start_date = String.valueOf(linkedActivities.getJSONObject(0).getString("start_date"));
        
        try {
            Assert.assertEquals(actual_activity_start_date, expected_activity_start_date);
            System.out.println("✔ PASS - Activity Start Date matched"+" Excel Value: "+expected_activity_start_date+" API Value: "+actual_activity_start_date);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Activity Start Date mismatch"+" Excel Value: "+expected_activity_start_date+" API Value: "+actual_activity_start_date);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Risk for linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_risk_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(10);
    }
    @Then("validate Linked Risk for linked Submittal with excel")
    public void validate_linked_risk_for_linked_submittal_with_excel() {
    	
    	JSONArray linkedSubmittals = material.getJSONArray("linked_submittals");
    	
    	String expected_Linked_Risk_for_linked_Submittal = excelRow.get("Expected_Value");

        String actual_Linked_Risk_for_linked_Submittal = String.valueOf(linkedSubmittals.getJSONObject(0).getString("risk"));
        
        try {
            Assert.assertEquals(actual_Linked_Risk_for_linked_Submittal, expected_Linked_Risk_for_linked_Submittal);
            System.out.println("✔ PASS - Linked Risk for linked Submittal matched"+" Excel Value: "+expected_Linked_Risk_for_linked_Submittal+" API Value: "+actual_Linked_Risk_for_linked_Submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Linked Risk for linked Submittal mismatch"+" Excel Value: "+expected_Linked_Risk_for_linked_Submittal+" API Value: "+actual_Linked_Risk_for_linked_Submittal);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Type for linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_type_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(11);
    }
    @Then("validate Linked Type for linked Submittal with excel")
    public void validate_linked_type_for_linked_submittal_with_excel() {
    	
    	JSONArray linkedSubmittals = material.getJSONArray("linked_submittals");
    	String expected_type_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_type_for_linked_submittal = String.valueOf(linkedSubmittals.getJSONObject(0).getString("type"));
        
        try {
            Assert.assertEquals(actual_type_for_linked_submittal, expected_type_for_linked_submittal);
            System.out.println("✔ PASS - Type for linked Submittal matched"+" Excel Value: "+expected_type_for_linked_submittal+" API Value: "+actual_type_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Type for linked Submittal mismatch"+" Excel Value: "+expected_type_for_linked_submittal+" API Value: "+actual_type_for_linked_submittal);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Linked Submittal Title")
    public void user_calls_materials_by_project_api_to_retrive_linked_submittal_title() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(12);
    }
    @Then("validate Linked Submittal Title with excel")
    public void validate_linked_submittal_title_with_excel() {
       
    	JSONArray linkedSubmittals = material.getJSONArray("linked_submittals");
    	
    	String expected_linked_submittal_title = excelRow.get("Expected_Value");

        String actual_linked_submittal_title = String.valueOf(linkedSubmittals.getJSONObject(0).getString("title"));
        
        try {
            Assert.assertEquals( actual_linked_submittal_title, expected_linked_submittal_title);
            System.out.println("✔ PASS - Linked Submittal Title matched"+" Excel Value: "+expected_linked_submittal_title+" API Value: "+actual_linked_submittal_title);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Linked Submittal Title mismatch"+" Excel Value: "+expected_linked_submittal_title+" API Value: "+actual_linked_submittal_title);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Status for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_status_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(13);
    }
    @Then("validate Status for Linked Submittal with excel")
    public void validate_status_for_linked_submittal_with_excel() {

    	JSONArray linkedSubmittals = material.getJSONArray("linked_submittals");
    	
    	String expected_status_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_status_for_linked_submittal = String.valueOf(linkedSubmittals.getJSONObject(0).getString("status"));
        
        try {
            Assert.assertEquals(actual_status_for_linked_submittal, expected_status_for_linked_submittal);
            System.out.println("✔ PASS - Status for Linked Submittal matched"+" Excel Value: "+expected_status_for_linked_submittal+" API Value: "+actual_status_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Status for Linked Submittal mismatch"+" Excel Value: "+expected_status_for_linked_submittal+" API Value: "+actual_status_for_linked_submittal);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Revision for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_revision_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(14);
    }
//    @Then("validate Revision for Linked Submittal with excel")
//    public void validate_revision_for_linked_submittal_with_excel() {
//    	
//    	JSONArray linkedSubmittals = material.getJSONArray("linked_submittals");
//    	
//    	String expected_revision_for_linked_submittal = excelRow.get("Expected_Value");
//    	String actual_revision_for_linked_submittal = linkedSubmittals.getJSONObject(0).optString("revision", "");
//        try {
//            Assert.assertEquals(actual_revision_for_linked_submittal, expected_revision_for_linked_submittal);
//            System.out.println("✔ PASS - Revision for Linked Submittal matched"+" Excel Value: "+expected_revision_for_linked_submittal+" API Value: "+actual_revision_for_linked_submittal);
//        } catch (AssertionError e) {
//            System.out.println("✘ FAIL - Revision for Linked Submittal mismatch"+" Excel Value: "+expected_revision_for_linked_submittal+" API Value: "+actual_revision_for_linked_submittal);
//            throw e;
//        }
//    }
    
    @Then("validate Revision for Linked Submittal with excel")
    public void validate_revision_for_linked_submittal_with_excel() {

        JSONArray linkedSubmittals = material.getJSONArray("linked_submittals");

        // Get expected value from Excel
        String expected_revision_for_linked_submittal =
                excelRow.get("Expected_Value");

        // Get actual value from API
        JSONObject submittal = linkedSubmittals.getJSONObject(0);

        String actual_revision_for_linked_submittal =
                submittal.isNull("revision")
                        ? "null"
                        : submittal.getString("revision");

        // Normalize Excel blank values
        if (expected_revision_for_linked_submittal == null ||
            expected_revision_for_linked_submittal.trim().isEmpty()) {
            expected_revision_for_linked_submittal = "null";
        }

        try {
            Assert.assertEquals(actual_revision_for_linked_submittal,
                    expected_revision_for_linked_submittal);

            System.out.println("✔ PASS - Revision for Linked Submittal matched"
                    + " Excel Value: " + expected_revision_for_linked_submittal
                    + " API Value: " + actual_revision_for_linked_submittal);

        } catch (AssertionError e) {

            System.out.println("✘ FAIL - Revision for Linked Submittal mismatch"
                    + " Excel Value: " + expected_revision_for_linked_submittal
                    + " API Value: " + actual_revision_for_linked_submittal);

            throw e;
        }
    }
   
   
  @Given("user calls Materials by Project API to retrive Name of Milestone one for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_name_of_milestone_one_for_linked_submittal() throws Exception 

    {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(15);
    }
    @Then("validate Name of Milestone one for Linked Submittal with excel")
    public void validate_name_of_milestone_one_for_linked_submittal_with_excel() {
    	
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");

      	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");

    	String expected_name_of_milestone_one_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_name_of_milestone_one_for_linked_submittal = String.valueOf(milestones.getJSONObject(0).getString("name"));
        
        try {
            Assert.assertEquals(actual_name_of_milestone_one_for_linked_submittal, expected_name_of_milestone_one_for_linked_submittal);
            System.out.println("✔ PASS - Name of Milestone one for Linked Submittal is matched"+" Excel Value: "+expected_name_of_milestone_one_for_linked_submittal+" API Value: "+actual_name_of_milestone_one_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Milestone one for Linked Submittal is mismatch"+" Excel Value: "+expected_name_of_milestone_one_for_linked_submittal+" API Value: "+actual_name_of_milestone_one_for_linked_submittal);
            throw e;
        }
    }

    @Given("user calls Materials by Project API to retrive Planned date of Milestone one for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_planned_date_of_milestone_one_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(16);
    }
    @Then("validate Planned date of Milestone one for Linked Submittal with excel")
    public void validate_planned_date_of_milestone_one_for_linked_submittal_with_excel() {

    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	
    	String expected_planned_date_of_milestone_one_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_planned_date_of_milestone_one_for_linked_submittal = String.valueOf(milestones.getJSONObject(0).getString("planned"));
        
        try {
            Assert.assertEquals(actual_planned_date_of_milestone_one_for_linked_submittal, expected_planned_date_of_milestone_one_for_linked_submittal);
            System.out.println("✔ PASS - Planned date of Milestone one for Linked Submittal is matched"+" Excel Value: "+expected_planned_date_of_milestone_one_for_linked_submittal+" API Value: "+actual_planned_date_of_milestone_one_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Planned date of Milestone one for Linked Submittal is mismatch"+" Excel Value: "+expected_planned_date_of_milestone_one_for_linked_submittal+" API Value: "+actual_planned_date_of_milestone_one_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Projected date of Milestone one for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_projected_date_of_milestone_one_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(17);
    }
    @Then("validate Projected date of Milestone one for Linked Submittal with excel")
    public void validate_projected_date_of_milestone_one_for_linked_submittal_with_excel() {
    	
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
        
    	String expected_projected_date_of_milestone_one_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_projected_date_of_milestone_one_for_linked_submittal = String.valueOf(milestones.getJSONObject(0).getString("projected"));
        
        try {
            Assert.assertEquals( actual_projected_date_of_milestone_one_for_linked_submittal, expected_projected_date_of_milestone_one_for_linked_submittal);
            System.out.println("✔ PASS - Projected date of Milestone one for Linked Submittal is matched"+" Excel Value: "+expected_projected_date_of_milestone_one_for_linked_submittal+" API Value: "+actual_projected_date_of_milestone_one_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Projected date of Milestone one for Linked Submittal is mismatch"+" Excel Value: "+expected_projected_date_of_milestone_one_for_linked_submittal+" API Value: "+actual_projected_date_of_milestone_one_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Sequence number of Milestone one for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_sequence_number_of_milestone_one_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(18);
    }
    @Then("validate Sequence number of Milestone one for Linked Submittal with excel")
    public void validate_sequence_number_of_milestone_one_for_linked_submittal_with_excel() {
    	
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
        
    	String expected_sequence_number_of_milestone_one_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_sequence_number_of_milestone_one_for_linked_submittal = String.valueOf(milestones.getJSONObject(0).getInt("sequence_no"));
        
        try {
            Assert.assertEquals(actual_sequence_number_of_milestone_one_for_linked_submittal, expected_sequence_number_of_milestone_one_for_linked_submittal);
            System.out.println("✔ PASS - Sequence number of Milestone one for Linked Submittal is matched"+" Excel Value: "+expected_sequence_number_of_milestone_one_for_linked_submittal+" API Value: "+actual_sequence_number_of_milestone_one_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Sequence number of Milestone one for Linked Submittal is mismatch"+" Excel Value: "+expected_sequence_number_of_milestone_one_for_linked_submittal+" API Value: "+actual_sequence_number_of_milestone_one_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Name of Milestone two for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_name_of_milestone_two_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(19);
    }
    @Then("validate Name of Milestone two for Linked Submittal with excel")
    public void validate_name_of_milestone_two_for_linked_submittal_with_excel() {

    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_name_of_milestone_two_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_name_of_milestone_two_for_linked_submittal = String.valueOf(milestones.getJSONObject(1).getString("name"));
        
        try {
            Assert.assertEquals(actual_name_of_milestone_two_for_linked_submittal, expected_name_of_milestone_two_for_linked_submittal);
            System.out.println("✔ PASS - Name of Milestone two for Linked Submittal is matched"+" Excel Value: "+expected_name_of_milestone_two_for_linked_submittal+" API Value: "+actual_name_of_milestone_two_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Milestone two for Linked Submittal is mismatch"+" Excel Value: "+expected_name_of_milestone_two_for_linked_submittal+" API Value: "+actual_name_of_milestone_two_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Planned date of Milestone two for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_planned_date_of_milestone_two_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(20);
    }
//    @Then("validate Planned date of Milestone two for Linked Submittal with excel")
//    public void validate_planned_date_of_milestone_two_for_linked_submittal_with_excel(Integer int1) {
//
//    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
//    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
//    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
//    	
//    	String expected_planned_date_of_milestone_two_for_linked_submittal = excelRow.get("Expected_Value");
//
//        String actual_planned_date_of_milestone_two_for_linked_submittal = String.valueOf(milestones.getJSONObject(1).getString("planned"));
//        
//        try {
//            Assert.assertEquals(actual_planned_date_of_milestone_two_for_linked_submittal, expected_planned_date_of_milestone_two_for_linked_submittal);
//            System.out.println("✔ PASS - Planned date of Milestone two for Linked Submittal is matched"+" Excel Value: "+expected_planned_date_of_milestone_two_for_linked_submittal+" API Value: "+actual_planned_date_of_milestone_two_for_linked_submittal);
//        } catch (AssertionError e) {
//            System.out.println("✘ FAIL - Planned date of Milestone two for Linked Submittal is mismatch"+" Excel Value: "+expected_planned_date_of_milestone_two_for_linked_submittal+" API Value: "+actual_planned_date_of_milestone_two_for_linked_submittal);
//            throw e;
//        }
//    }
    
    @Then("validate Planned date of Milestone two for Linked Submittal with excel")
    public void validate_planned_date_of_milestone_two_for_linked_submittal_with_excel() {

        JSONArray linkedSubmittals = material.getJSONArray("linked_submittals");
        JSONObject linkedSubmittal = linkedSubmittals.getJSONObject(0);
        JSONArray milestones = linkedSubmittal.getJSONArray("milestones");

        // Milestone 2 = index 1
        JSONObject milestoneTwo = milestones.getJSONObject(1);

        String expectedPlannedDate = excelRow.get("Expected_Value");

        // Use optString for safety (avoids crash if null)
        String actualPlannedDate = milestoneTwo.optString("planned", "");

        try {
            Assert.assertEquals(actualPlannedDate, expectedPlannedDate);
            System.out.println("✔ PASS - Planned date of Milestone two matched"
                    + " Excel Value: " + expectedPlannedDate
                    + " API Value: " + actualPlannedDate);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Planned date of Milestone two mismatch"
                    + " Excel Value: " + expectedPlannedDate
                    + " API Value: " + actualPlannedDate);
            throw e;
        }
    }

    
    @Given("user calls Materials by Project API to retrive Projected date of Milestone two for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_projected_date_of_milestone_two_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(21);
    }
    @Then("Validate Projected date of Milestone two for Linked Submittal with excel")
    public void validate_projected_date_of_milestone_two_for_linked_submittal_with_excel() {

    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_projected_date_of_milestone_two_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_projected_date_of_milestone_two_for_linked_submittal = String.valueOf(milestones.getJSONObject(1).getString("projected"));
        
        try {
            Assert.assertEquals(actual_projected_date_of_milestone_two_for_linked_submittal, expected_projected_date_of_milestone_two_for_linked_submittal);
            System.out.println("✔ PASS - Projected date of Milestone two for Linked Submittal is matched" +" Excel Value: "+expected_projected_date_of_milestone_two_for_linked_submittal+" API Value: "+actual_projected_date_of_milestone_two_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Projected date of Milestone two for Linked Submittal is mismatch" +" Excel Value: "+expected_projected_date_of_milestone_two_for_linked_submittal+" API Value: "+actual_projected_date_of_milestone_two_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Sequence number of Milestone two for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_sequence_number_of_milestone_two_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(22);
    }
    @Then("Validate Sequence number of Milestone two for Linked Submittal with excel")
    public void validate_sequence_number_of_milestone_two_for_linked_submittal_with_excel() {
        
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_sequence_number_of_milestone_two_for_linked_submittal = excelRow.get("Expected_Value");
System.out.println("");
        String actual_sequence_number_of_milestone_two_for_linked_submittal = String.valueOf(milestones.getJSONObject(1).getInt("sequence_no"));
        
        try {
            Assert.assertEquals(actual_sequence_number_of_milestone_two_for_linked_submittal, expected_sequence_number_of_milestone_two_for_linked_submittal);
            System.out.println("✔ PASS - Sequence number of Milestone two for Linked Submittal is matched"+" Excel Value: "+expected_sequence_number_of_milestone_two_for_linked_submittal+" API Value: "+actual_sequence_number_of_milestone_two_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Sequence number of Milestone two for Linked Submittal is mismatch"+" Excel Value: "+expected_sequence_number_of_milestone_two_for_linked_submittal+" API Value: "+actual_sequence_number_of_milestone_two_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Name of Milestone three for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_name_of_milestone_three_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(23);
    }
    @Then("Validate Name of Milestone three for Linked Submittal with excel")
    public void validate_name_of_milestone_three_for_linked_submittal_with_excel() {
        
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_name_of_milestone_three_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_name_of_milestone_three_for_linked_submittal = String.valueOf(milestones.getJSONObject(2).getString("name"));
        
        try {
            Assert.assertEquals(actual_name_of_milestone_three_for_linked_submittal, expected_name_of_milestone_three_for_linked_submittal);
            System.out.println("✔ PASS - Name of Milestone three for Linked Submittal is matched"+" Excel Value: "+expected_name_of_milestone_three_for_linked_submittal+" API Value: "+actual_name_of_milestone_three_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Milestone three for Linked Submittal is mismatch"+" Excel Value: "+expected_name_of_milestone_three_for_linked_submittal+" API Value: "+actual_name_of_milestone_three_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Planned date of Milestone three for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_planned_date_of_milestone_three_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(24);
    }
    @Then("Validate Planned date of Milestone three for Linked Submittal with excel")
    public void validate_planned_date_of_milestone_three_for_linked_submittal_with_excel() {
        
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_planned_date_of_milestone_three_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_planned_date_of_milestone_three_for_linked_submittal = String.valueOf(milestones.getJSONObject(2).getString("planned"));
        
        try {
            Assert.assertEquals(actual_planned_date_of_milestone_three_for_linked_submittal, expected_planned_date_of_milestone_three_for_linked_submittal);
            System.out.println("✔ PASS - Planned date of Milestone three for Linked Submittal is matched"+" Excel Value: "+expected_planned_date_of_milestone_three_for_linked_submittal+" API Value: "+actual_planned_date_of_milestone_three_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Planned date of Milestone three for Linked Submittal is mismatch"+" Excel Value: "+expected_planned_date_of_milestone_three_for_linked_submittal+" API Value: "+actual_planned_date_of_milestone_three_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Projected date of Milestone three for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_projected_date_of_milestone_three_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(25);
    }
    @Then("Validate Projected date of Milestone three for Linked Submittal with excel")
    public void validate_projected_date_of_milestone_three_for_linked_submittal_with_excel() {
        
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_projected_date_of_milestone_three_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_projected_date_of_milestone_three_for_linked_submittal = String.valueOf(milestones.getJSONObject(2).getString("projected"));
        
        try {
            Assert.assertEquals(actual_projected_date_of_milestone_three_for_linked_submittal, expected_projected_date_of_milestone_three_for_linked_submittal);
            System.out.println("✔ PASS - Projected date of Milestone three for Linked Submittal is matched"+" Excel Value: "+expected_projected_date_of_milestone_three_for_linked_submittal+" API Value: "+actual_projected_date_of_milestone_three_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Projected date of Milestone three for Linked Submittal is mismatch"+" Excel Value: "+expected_projected_date_of_milestone_three_for_linked_submittal+" API Value: "+actual_projected_date_of_milestone_three_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Sequence number of Milestone three for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_sequence_number_of_milestone_three_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(26);
    }
    @Then("Validate Sequence number of Milestone three for Linked Submittal with excel")
    public void validate_sequence_number_of_milestone_three_for_linked_submittal_with_excel() {
        
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_sequence_number_of_milestone_three_for_linked_submittal = excelRow.get("Expected_Value");
System.out.println("");
        String actual_sequence_number_of_milestone_three_for_linked_submittal = String.valueOf(milestones.getJSONObject(2).getInt("sequence_no"));
        
        try {
            Assert.assertEquals(actual_sequence_number_of_milestone_three_for_linked_submittal, expected_sequence_number_of_milestone_three_for_linked_submittal);
            System.out.println("✔ PASS - Sequence number of Milestone two for Linked Submittal is matched"+" Excel Value: "+expected_sequence_number_of_milestone_three_for_linked_submittal+" API Value: "+actual_sequence_number_of_milestone_three_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Sequence number of Milestone two for Linked Submittal is mismatch"+" Excel Value: "+expected_sequence_number_of_milestone_three_for_linked_submittal+" API Value: "+actual_sequence_number_of_milestone_three_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Name of Milestone four for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_name_of_milestone_four_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(27);
    }
    @Then("Validate Name of Milestone four for Linked Submittal with excel")
    public void validate_name_of_milestone_four_for_linked_submittal_with_excel() {

    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_name_of_milestone_four_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_name_of_milestone_four_for_linked_submittal = String.valueOf(milestones.getJSONObject(3).getString("name"));
        
        try {
            Assert.assertEquals(actual_name_of_milestone_four_for_linked_submittal, expected_name_of_milestone_four_for_linked_submittal);
            System.out.println("✔ PASS - Name of Milestone four for Linked Submittal is matched"+" Excel Value: "+expected_name_of_milestone_four_for_linked_submittal+" API Value: "+actual_name_of_milestone_four_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Milestone four for Linked Submittal is mismatch"+" Excel Value: "+expected_name_of_milestone_four_for_linked_submittal+" API Value: "+actual_name_of_milestone_four_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Planned date of Milestone four for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_planned_date_of_milestone_four_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(28);
    }
    @Then("Validate Planned date of Milestone four for Linked Submittal with excel")
    public void validate_planned_date_of_milestone_four_for_linked_submittal_with_excel() {
        
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");

    	String expected_planned_date_of_milestone_four_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_planned_date_of_milestone_four_for_linked_submittal = String.valueOf(milestones.getJSONObject(3).getString("planned"));
        
        try {
            Assert.assertEquals( actual_planned_date_of_milestone_four_for_linked_submittal, expected_planned_date_of_milestone_four_for_linked_submittal);
            System.out.println("✔ PASS - Planned date of Milestone four for Linked Submittal is matched"+" Excel Value: "+expected_planned_date_of_milestone_four_for_linked_submittal+" API Value: "+actual_planned_date_of_milestone_four_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Planned date of Milestone four for Linked Submittal is mismatch"+" Excel Value: "+expected_planned_date_of_milestone_four_for_linked_submittal+" API Value: "+actual_planned_date_of_milestone_four_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Projected date of Milestone four for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_projected_date_of_milestone_four_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(29);
    }
    @Then("Validate Projected date of Milestone four for Linked Submittal with excel")
    public void validate_projected_date_of_milestone_for_linked_submittal_four_with_excel() {
        
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_projected_date_of_milestone_four_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_projected_date_of_milestone_four_for_linked_submittal = String.valueOf(milestones.getJSONObject(3).getString("projected"));
        
        try {
            Assert.assertEquals(actual_projected_date_of_milestone_four_for_linked_submittal, expected_projected_date_of_milestone_four_for_linked_submittal);
            System.out.println("✔ PASS - Projected date of Milestone four for Linked Submittal is matched" +" Excel Value: "+expected_projected_date_of_milestone_four_for_linked_submittal+" API Value: "+actual_projected_date_of_milestone_four_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Projected date of Milestone four for Linked Submittal is mismatch" +" Excel Value: "+expected_projected_date_of_milestone_four_for_linked_submittal+" API Value: "+actual_projected_date_of_milestone_four_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Sequence number of Milestone four for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_sequence_number_of_milestone_four_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(30);
    }
    @Then("Validate Sequence number of Milestone four for Linked Submittal with excel")
    public void validate_sequence_number_of_milestone_four_for_linked_submittal_with_excel() throws Exception {
        
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_sequence_number_of_milestone_four_for_linked_submittal = excelRow.get("Expected_Value");
System.out.println("");
        String actual_sequence_number_of_milestone_four_for_linked_submittal = String.valueOf(milestones.getJSONObject(3).getInt("sequence_no"));
        
        try {
            Assert.assertEquals(actual_sequence_number_of_milestone_four_for_linked_submittal, expected_sequence_number_of_milestone_four_for_linked_submittal);
            System.out.println("✔ PASS - Sequence number of Milestone two for Linked Submittal is matched"+" Excel Value: "+expected_sequence_number_of_milestone_four_for_linked_submittal+" API Value: "+actual_sequence_number_of_milestone_four_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Sequence number of Milestone two for Linked Submittal is mismatch"+" Excel Value: "+expected_sequence_number_of_milestone_four_for_linked_submittal+" API Value: "+actual_sequence_number_of_milestone_four_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Name of Milestone five for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_name_of_milestone_five_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(31);
    }
    @Then("Validate Name of Milestone five for Linked Submittal with excel")
    public void validate_name_of_milestone_five_for_linked_submittal_with_excel() {
        
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_name_of_milestone_five_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_name_of_milestone_five_for_linked_submittal = String.valueOf(milestones.getJSONObject(4).getString("name"));
        
        try {
            Assert.assertEquals(actual_name_of_milestone_five_for_linked_submittal, expected_name_of_milestone_five_for_linked_submittal);
            System.out.println("✔ PASS - Name of Milestone five for Linked Submittal is matched"+" Excel Value: "+expected_name_of_milestone_five_for_linked_submittal+" API Value: "+actual_name_of_milestone_five_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Milestone five for Linked Submittal is mismatch"+" Excel Value: "+expected_name_of_milestone_five_for_linked_submittal+" API Value: "+actual_name_of_milestone_five_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Planned date of Milestone five for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_planned_date_of_milestone_five_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(32);
    }
    @Then("Validate Planned date of Milestone five for Linked Submittal with excel")
    public void validate_planned_date_of_milestone_five_for_linked_submittal_with_excel() throws Exception {
    	
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_planned_date_of_milestone_five_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_planned_date_of_milestone_five_for_linked_submittal = String.valueOf(milestones.getJSONObject(4).getString("planned"));
        
        try {
            Assert.assertEquals(actual_planned_date_of_milestone_five_for_linked_submittal, expected_planned_date_of_milestone_five_for_linked_submittal);
            System.out.println("✔ PASS - Planned date of Milestone five for Linked Submittal is matched" +" Excel Value: "+expected_planned_date_of_milestone_five_for_linked_submittal+" API Value: "+actual_planned_date_of_milestone_five_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Planned date of Milestone five for Linked Submittal is mismatch" +" Excel Value: "+expected_planned_date_of_milestone_five_for_linked_submittal+" API Value: "+actual_planned_date_of_milestone_five_for_linked_submittal);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Projected date of Milestone five for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_projected_date_of_milestone_five_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(33);
    }
    @Then("Validate Projected date of Milestone five for Linked Submittal with excel")
    public void validate_projected_date_of_milestone_five_for_linked_submittal_with_excel() {
        
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_projected_date_of_milestone_five_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_projected_date_of_milestone_five_for_linked_submittal = String.valueOf(milestones.getJSONObject(4).getString("projected"));
        
        try {
            Assert.assertEquals(actual_projected_date_of_milestone_five_for_linked_submittal, expected_projected_date_of_milestone_five_for_linked_submittal);
            System.out.println("✔ PASS - Projected date of Milestone five for Linked Submittal is matched" +" Excel Value: "+expected_projected_date_of_milestone_five_for_linked_submittal+" API Value: "+actual_projected_date_of_milestone_five_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Projected date of Milestone five for Linked Submittal is mismatch" +" Excel Value: "+expected_projected_date_of_milestone_five_for_linked_submittal+" API Value: "+actual_projected_date_of_milestone_five_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Sequence number of Milestone five for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_sequence_number_of_milestone_five_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(34);
    }
    @Then("Validate Sequence number of Milestone five for Linked Submittal with excel")
    public void validate_sequence_number_of_milestone_five_for_linked_submittal_with_excel() throws Exception {
        
    	JSONArray milestonelinkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = milestonelinkedSubmittals.getJSONObject(0);
    	JSONArray milestones = linkedSubmittal.getJSONArray("milestones");
    	
    	String expected_sequence_number_of_milestone_five_for_linked_submittal = excelRow.get("Expected_Value");
System.out.println("");
        String actual_sequence_number_of_milestone_five_for_linked_submittal = String.valueOf(milestones.getJSONObject(4).getInt("sequence_no"));
        
        try {
            Assert.assertEquals(actual_sequence_number_of_milestone_five_for_linked_submittal, expected_sequence_number_of_milestone_five_for_linked_submittal);
            System.out.println("✔ PASS - Sequence number of Milestone two for Linked Submittal is matched"+" Excel Value: "+expected_sequence_number_of_milestone_five_for_linked_submittal+" API Value: "+actual_sequence_number_of_milestone_five_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Sequence number of Milestone two for Linked Submittal is mismatch"+" Excel Value: "+expected_sequence_number_of_milestone_five_for_linked_submittal+" API Value: "+actual_sequence_number_of_milestone_five_for_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Actual Float for Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_actual_float_for_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(35);
    }
    @Then("Validate Actual Float for Linked Submittal with excel")
    public void validate_actual_float_for_linked_submittal_with_excel() {

    	JSONArray linkedSubmittals = material.getJSONArray("linked_submittals");
    	
    	String expected_actual_float_for_linked_submittal = excelRow.get("Expected_Value");

        String actual_actual_float_for_linked_submittal = String.valueOf(linkedSubmittals.getJSONObject(0).getInt("actual_float"));
        
        try {
            Assert.assertEquals(actual_actual_float_for_linked_submittal,expected_actual_float_for_linked_submittal);
            System.out.println("✔ PASS - Actual Float for Linked Submittal is matched" +" Excel Value: "+expected_actual_float_for_linked_submittal+" API Value: "+actual_actual_float_for_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Actual Float for Linked Submittal is mismatch" +" Excel Value: "+expected_actual_float_for_linked_submittal+" API Value: "+actual_actual_float_for_linked_submittal);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Spec section number of Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_spec_section_number_of_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(36);
    }
    @Then("Validate Spec section number of Linked Submittal with excel")
    public void validate_spec_section_number_of_linked_submittal_with_excel() throws Exception {
    	
    	String expected_spec_section_number_of_linked_submittal = excelRow.get("Expected_Value");
    	JSONArray linkedSubmittals = material.getJSONArray("linked_submittals");
    	JSONObject linkedSubmittal = linkedSubmittals.getJSONObject(0);

    	JSONArray specSections = linkedSubmittal.getJSONArray("spec_sections");
    	JSONObject specSection = specSections.getJSONObject(0);

    	String actual_spec_section_number_of_linked_submittal = specSection.getString("section_number");
        try {
            Assert.assertEquals(actual_spec_section_number_of_linked_submittal,expected_spec_section_number_of_linked_submittal);
            System.out.println("✔ PASS - Spec section number of Linked Submittal is matched" +" Excel Value: "+expected_spec_section_number_of_linked_submittal+" API Value: "+actual_spec_section_number_of_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Spec section number of Linked Submittal is mismatch" +" Excel Value: "+expected_spec_section_number_of_linked_submittal+" API Value: "+actual_spec_section_number_of_linked_submittal);
            throw e;
        }
    	
    }

    
    @Given("user calls Materials by Project API to retrive workflow status of Linked Submittal")
    public void user_calls_materials_by_project_api_to_retrive_workflow_status_of_linked_submittal() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(37);
    }
    @Then("Validate workflow status of Linked Submittal with excel")
    public void validate_workflow_status_of_linked_submittal_with_excel() {
        
//    	String expected_workflow_status_of_linked_submittal = excelRow.get("Expected_Value");
//
//        String actual_workflow_status_of_linked_submittal = String.valueOf(material.get("linked_submittals[0].workflow_status"));
      
    	JSONArray linkedSubmittals = material.getJSONArray("linked_submittals");
    	String expected_workflow_status_of_linked_submittal = excelRow.get("Expected_Value");

    	        String actual_workflow_status_of_linked_submittal = 
    	String.valueOf(linkedSubmittals.getJSONObject(0).getString("workflow_status"));    	
    	
        try {
            Assert.assertEquals(actual_workflow_status_of_linked_submittal, expected_workflow_status_of_linked_submittal);
            System.out.println("✔ PASS - workflow status of Linked Submittal is matched" +" Excel Value: "+expected_workflow_status_of_linked_submittal+" API Value: "+actual_workflow_status_of_linked_submittal);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - workflow status of Linked Submittal is mismatch" +" Excel Value: "+expected_workflow_status_of_linked_submittal+" API Value: "+actual_workflow_status_of_linked_submittal);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive assigned Manufacturer")
    public void user_calls_materials_by_project_api_to_retrive_assigned_manufacturer() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(38);
    }
    @Then("Validate assigned Manufacturer with excel")
    public void validate_assigned_manufacturer_with_excel() {
        
    	String expected_assigned_manufacturer = excelRow.get("Expected_Value");

        String actual_assigned_manufacturer = String.valueOf(material.get("manufacturer"));
        
        try {
            Assert.assertEquals(actual_assigned_manufacturer, expected_assigned_manufacturer);
            System.out.println("✔ PASS - Assigned Manufacturer is matched" +" Excel Value: "+expected_assigned_manufacturer+" API Value: "+actual_assigned_manufacturer);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Assigned Manufacturer is mismatch" +" Excel Value: "+expected_assigned_manufacturer+" API Value: "+actual_assigned_manufacturer);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Material Size")
    public void user_calls_materials_by_project_api_to_retrive_material_size() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(39);
    }
    @Then("Validate Material Size with excel")
    public void validate_material_size_with_excel() {
        
    	String expected_material_size = excelRow.get("Expected_Value");

        String actual_material_size = String.valueOf(material.get("material_size"));
        
        try {
            Assert.assertEquals(actual_material_size, expected_material_size);
            System.out.println("✔ PASS - Material Size is matched"+" Excel Value: "+expected_material_size+" API Value: "+actual_material_size);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Material Size is mismatch"+" Excel Value: "+expected_material_size+" API Value: "+actual_material_size);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Workflow state of Material")
    public void user_calls_materials_by_project_api_to_retrive_workflow_state_of_material() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(40);
    }
    @Then("Validate Workflow state of Material with excel")
    public void validate_workflow_state_of_material_with_excel() {
        
    	String expected_workflow_state_of_material = excelRow.get("Expected_Value");

        String actual_workflow_state_of_material = String.valueOf(material.get("milestone_state"));
        
        try {
            Assert.assertEquals(actual_workflow_state_of_material, expected_workflow_state_of_material);
            System.out.println("✔ PASS - Workflow state of Material is matched" +" Excel Value: "+expected_workflow_state_of_material+" API Value: "+actual_workflow_state_of_material);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Workflow state of Material is mismatch" +" Excel Value: "+expected_workflow_state_of_material+" API Value: "+actual_workflow_state_of_material);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Next Action for Material")
    public void user_calls_materials_by_project_api_to_retrive_next_action_for_material() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(41);
    }
    @Then("Validate Next Action for Material with excel")
    public void validate_next_action_for_material_with_excel() {
        
    	String expected_next_action_for_material = excelRow.get("Expected_Value");

        String actual_next_action_for_material = String.valueOf(material.get("next_action"));
        
        try {
            Assert.assertEquals(actual_next_action_for_material, expected_next_action_for_material);
            System.out.println("✔ PASS - Next Action for Material is matched" +" Excel Value: "+expected_next_action_for_material+" API Value: "+actual_next_action_for_material);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Next Action for Material is mismatch" +" Excel Value: "+expected_next_action_for_material+" API Value: "+actual_next_action_for_material);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive next Planned Deadline")
    public void user_calls_materials_by_project_api_to_retrive_next_planned_deadline() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(42);
    }
    @Then("Validate next Planned Deadline with excel")
    public void validate_next_planned_deadline_with_excel() {
        
    	String expected_next_planned_deadline = excelRow.get("Expected_Value");

        String actual_next_planned_deadline = String.valueOf(material.get("next_planned_deadline"));
        
        try {
            Assert.assertEquals(actual_next_planned_deadline, expected_next_planned_deadline);
            System.out.println("✔ PASS - Next Planned Deadline is matched" +" Excel Value: "+expected_next_planned_deadline+" API Value: "+actual_next_planned_deadline);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Next Planned Deadline is mismatch" +" Excel Value: "+expected_next_planned_deadline+" API Value: "+actual_next_planned_deadline);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Material Number")
    public void user_calls_materials_by_project_api_to_retrive_material_number() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(43);
    }
    @Then("Validate Material Number with excel")
    public void validate_material_number_with_excel() {
        
    	String expected_material_number = excelRow.get("Expected_Value");

        String actual_material_number = String.valueOf(material.get("number"));
        
        try {
            Assert.assertEquals(actual_material_number, expected_material_number);
            System.out.println("✔ PASS - Material Number is matched" +" Excel Value: "+expected_material_number+" API Value: "+actual_material_number);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Material Number is mismatch" +" Excel Value: "+expected_material_number+" API Value: "+actual_material_number);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive part number")
    public void user_calls_materials_by_project_api_to_retrive_part_number() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(44);
    }
    @Then("Validate part number with excel")
    public void validate_part_number_with_excel() {
        
    	String expected_part_number = excelRow.get("Expected_Value");

        String actual_part_number = String.valueOf(material.get("part_number"));
        
        try {
            Assert.assertEquals(actual_part_number, expected_part_number);
            System.out.println("✔ PASS - part number is matched"+" Excel Value: "+expected_part_number+" API Value: "+actual_part_number);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - part number is mismatch"+" Excel Value: "+expected_part_number+" API Value: "+actual_part_number);
            throw e;
        }
    	
    }

    @Given("user calls Materials by Project API to retrive Planned Float")
    public void user_calls_materials_by_project_api_to_retrive_planned_float() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(45);
    }
    @Then("Validate Planned Float with excel")
    public void validate_planned_float_with_excel() {
        
    	String expected_planned_float = excelRow.get("Expected_Value");

        String actual_planned_float = String.valueOf(material.get("planned_float"));
        
        try {
            Assert.assertEquals(actual_planned_float, expected_planned_float);
            System.out.println("✔ PASS - Planned Float is matched"+" Excel Value: "+expected_planned_float+" API Value: "+actual_planned_float);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Planned Float is mismatch"+" Excel Value: "+expected_planned_float+" API Value: "+actual_planned_float);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Project ID")
    public void user_calls_materials_by_project_api_to_retrive_project_id() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(46);
    }
    @Then("Validate Project ID with excel")
    public void validate_project_id_with_excel() {
    	
    	String expected_project_id = excelRow.get("Expected_Value");

        String actual_project_id = String.valueOf(material.get("project_id"));
        
        try {
            Assert.assertEquals(actual_project_id, expected_project_id);
            System.out.println("✔ PASS - Project ID is matched"+" Excel Value: "+expected_project_id+" API Value: "+actual_project_id);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Project ID is mismatch"+" Excel Value: "+expected_project_id+" API Value: "+actual_project_id);
            throw e;
        }
        
    }
    
    @Given("user calls Materials by Project API to retrive name of Project Location")
    public void user_calls_materials_by_project_api_to_retrive_name_of_project_location() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(47);
    }
    @Then("Validate name of Project Location with excel")
    public void validate_name_of_project_location_with_excel() {
        
    	String expected_name_of_project_location = excelRow.get("Expected_Value");

        String actual_name_of_project_location = String.valueOf(material.get("project_locations[].name"));
        
        try {
            Assert.assertEquals(actual_name_of_project_location, expected_name_of_project_location);
            System.out.println("✔ PASS - Name of Project Location is matched"+" Excel Value: "+expected_name_of_project_location+" API Value: "+actual_name_of_project_location);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Project Location is mismatch"+" Excel Value: "+expected_name_of_project_location+" API Value: "+actual_name_of_project_location);
            throw e;
        }
    	
    	
    }
    
    @Given("user calls Materials by Project API to retrive Projected Last Milestone Date")
    public void user_calls_materials_by_project_api_to_retrive_projected_last_milestone_date() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(48);
    }
    @Then("Validate Projected Last Milestone Date with excel")
    public void validate_projected_last_milestone_date_with_excel() {
        
    	String expected_projected_last_milestone_date = excelRow.get("Expected_Value");

        String actual_projected_last_milestone_date = String.valueOf(material.get("projected_last_milestone_date"));
        
        try {
            Assert.assertEquals(actual_projected_last_milestone_date, expected_projected_last_milestone_date);
            System.out.println("✔ PASS - Projected Last Milestone Date is matched"+" Excel Value: "+expected_projected_last_milestone_date+" API Value: "+actual_projected_last_milestone_date);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Projected Last Milestone Date is mismatch"+" Excel Value: "+expected_projected_last_milestone_date+" API Value: "+actual_projected_last_milestone_date);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Purchase order")
    public void user_calls_materials_by_project_api_to_retrive_purchase_order() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(49);
    }
    @Then("Validate Purchase order with excel")
    public void validate_purchase_order_with_excel() {
        
    	String expected_purchase_order = excelRow.get("Expected_Value");

        String actual_purchase_order = String.valueOf(material.get("purchase_order"));
        
        try {
            Assert.assertEquals(actual_purchase_order, expected_purchase_order);
            System.out.println("✔ PASS - Purchase order is matched"+" Excel Value: "+expected_purchase_order+" API Value: "+actual_purchase_order);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Purchase order is mismatch"+" Excel Value: "+expected_purchase_order+" API Value: "+actual_purchase_order);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive quantity of Material")
    public void user_calls_materials_by_project_api_to_retrive_quantity_of_material() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(50);
    }
    @Then("Validate quantity of Material with excel")
    public void validate_quantity_of_material_with_excel() {
        
    	String expected_quantity_of_material = excelRow.get("Expected_Value");

        String actual_quantity_of_material = String.valueOf(material.get("quantity"));
        
        try {
            Assert.assertEquals(actual_quantity_of_material, expected_quantity_of_material);
            System.out.println("✔ PASS - Quantity of Material is matched"+" Excel Value: "+expected_quantity_of_material+" API Value: "+actual_quantity_of_material);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Quantity of Material is mismatch"+" Excel Value: "+expected_quantity_of_material+" API Value: "+actual_quantity_of_material);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Quantity unit of Material")
    public void user_calls_materials_by_project_api_to_retrive_quantity_unit_of_material() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(51);
    }
    @Then("Validate Quantity unit of Material with excel")
    public void validate_quantity_unit_of_material_with_excel() {
        
    	String expected_quantity_unit_of_material = excelRow.get("Expected_Value");

        String actual_quantity_unit_of_material = String.valueOf(material.get("material_quantity_unit"));
        
        try {
            Assert.assertEquals(actual_quantity_unit_of_material, expected_quantity_unit_of_material);
            System.out.println("✔ PASS - Quantity unit of Material is matched" +" Excel Value: "+expected_quantity_unit_of_material+" API Value: "+actual_quantity_unit_of_material);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Quantity unit of Material is mismatch" +" Excel Value: "+expected_quantity_unit_of_material+" API Value: "+actual_quantity_unit_of_material);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Responsible contractor Name")
    public void user_calls_materials_by_project_api_to_retrive_responsible_contractor_name() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(52);
    }
    @Then("Validate Responsible contractor Name with excel")
    public void validate_responsible_contractor_name_with_excel() {
        
    	String expected_responsible_contractor_name = excelRow.get("Expected_Value");

        String actual_responsible_contractor_name = String.valueOf(material.get("responsible_contractor_name"));
        
        try {
            Assert.assertEquals(actual_responsible_contractor_name, expected_responsible_contractor_name);
            System.out.println("✔ PASS - Responsible contractor Name is matched" +" Excel Value: "+expected_responsible_contractor_name+" API Value: "+actual_responsible_contractor_name);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Responsible contractor Name is mismatch" +" Excel Value: "+expected_responsible_contractor_name+" API Value: "+actual_responsible_contractor_name);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Risk for Material")
    public void user_calls_materials_by_project_api_to_retrive_risk_for_material() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(53);
    }
    @Then("Validate Risk for Material with excel")
    public void validate_risk_for_material_with_excel() {
        
    	String expected_risk_for_material = excelRow.get("Expected_Value");

        String actual_risk_for_material = String.valueOf(material.get("risk"));
        
        try {
            Assert.assertEquals(actual_risk_for_material, expected_risk_for_material);
            System.out.println("✔ PASS - Risk for Material is matched" +" Excel Value: "+expected_risk_for_material+" API Value: "+actual_risk_for_material);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Risk for Material is mismatch" +" Excel Value: "+expected_risk_for_material+" API Value: "+actual_risk_for_material);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Sequence ID of Material")
    public void user_calls_materials_by_project_api_to_retrive_sequence_id_of_material() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(54);
    }
    @Then("Validate Sequence ID of Material with excel")
    public void validate_sequence_id_of_material_with_excel() {
        
    	String expected_sequence_id_of_material = excelRow.get("Expected_Value");

        String actual_sequence_id_of_material = String.valueOf(material.get("sequence_id"));
        
        try {
            Assert.assertEquals(actual_sequence_id_of_material, expected_sequence_id_of_material);
            System.out.println("✔ PASS - Sequence ID of Material is matched"+" Excel Value: "+expected_sequence_id_of_material+" API Value: "+actual_sequence_id_of_material);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Sequence ID of Material is mismatch"+" Excel Value: "+expected_sequence_id_of_material+" API Value: "+actual_sequence_id_of_material);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Serial number of Material")
    public void user_calls_materials_by_project_api_to_retrive_serial_number_of_material() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(55);
    }
    @Then("Validate Serial number of Material with excel")
    public void validate_serial_number_of_material_with_excel() {
        
    	String expected_serial_number_of_material = excelRow.get("Expected_Value");

        String actual_serial_number_of_material = String.valueOf(material.get("serial_number"));
        
        try {
            Assert.assertEquals(actual_serial_number_of_material, expected_serial_number_of_material);
            System.out.println("✔ PASS - Serial number of Material is matched" +" Excel Value: "+expected_serial_number_of_material+" API Value: "+actual_serial_number_of_material);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Serial number of Material is mismatch" +" Excel Value: "+expected_serial_number_of_material+" API Value: "+actual_serial_number_of_material);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Shipping location name for Material")
    public void user_calls_materials_by_project_api_to_retrive_shipping_location_name_for_material() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(56);
    }
    @Then("Validate Shipping location name for Material with excel")
    public void validate_shipping_location_name_for_material_with_excel() {
        
    	String expected_shipping_location_name_for_material = excelRow.get("Expected_Value");

        String actual_shipping_location_name_for_material = String.valueOf(material.get("shipping_location[].label"));
        
        try {
            Assert.assertEquals(actual_shipping_location_name_for_material, expected_shipping_location_name_for_material);
            System.out.println("✔ PASS - Shipping location name for Material is matched" +" Excel Value: "+expected_shipping_location_name_for_material+" API Value: "+actual_shipping_location_name_for_material);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Shipping location name for Material is mismatch" +" Excel Value: "+expected_shipping_location_name_for_material+" API Value: "+actual_shipping_location_name_for_material);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive  Material size unit")
    public void user_calls_materials_by_project_api_to_retrive_material_size_unit() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(57);
    }
    @Then("Validate Material size unit with excel")
    public void validate_material_size_unit_with_excel() {
        
    	String expected_material_size_unit = excelRow.get("Expected_Value");

        String actual_material_size_unit = String.valueOf(material.get("material_size_unit"));
        
        try {
            Assert.assertEquals(actual_material_size_unit, expected_material_size_unit);
            System.out.println("✔ PASS - Material size unit is matched" +" Excel Value: "+expected_material_size_unit+" API Value: "+actual_material_size_unit);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Material size unit is mismatch" +" Excel Value: "+expected_material_size_unit+" API Value: "+actual_material_size_unit);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Spec Section Name")
    public void user_calls_materials_by_project_api_to_retrive_spec_section_name() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(58);
    }
    @Then("Validate Spec Section Name with excel")
    public void validate_spec_section_name_with_excel() {
        
    	String expected_spec_section_name = excelRow.get("Expected_Value");

        String actual_spec_section_name = String.valueOf(material.get("spec_sections[].name"));
        
        try {
            Assert.assertEquals(actual_spec_section_name, expected_spec_section_name);
            System.out.println("✔ PASS - Spec Section Name is matched" +" Excel Value: "+expected_spec_section_name+" API Value: "+actual_spec_section_name);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Spec Section Name is mismatch" +" Excel Value: "+expected_spec_section_name+" API Value: "+actual_spec_section_name);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Spec section number")
    public void user_calls_materials_by_project_api_to_retrive_spec_section_number() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(59);
    }
    @Then("Validate Spec section number with excel")
    public void validate_spec_section_number_with_excel() {
        
    	String expected_spec_section_number = excelRow.get("Expected_Value");

        String actual_spec_section_number = String.valueOf(material.get("spec_sections[].number"));
        
        try {
            Assert.assertEquals(actual_spec_section_number, expected_spec_section_number);
            System.out.println("✔ PASS - Spec Section number is matched" +" Excel Value: "+expected_spec_section_number+" API Value: "+actual_spec_section_number);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Spec Section number is mismatch" +" Excel Value: "+expected_spec_section_number+" API Value: "+actual_spec_section_number);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive tag name of Material")
    public void user_calls_materials_by_project_api_to_retrive_tag_name_of_material() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(60);
    }
    @Then("Validate tag name of Material with excel")
    public void validate_tag_name_of_material_with_excel() {
    	
    	String expected_tag_name_of_material = excelRow.get("Expected_Value");

        String actual_tag_name_of_material = String.valueOf(material.get("tag_name"));
        
        try {
            Assert.assertEquals(actual_tag_name_of_material, expected_tag_name_of_material);
            System.out.println("✔ PASS - Tag name of Material is matched" +" Excel Value: "+expected_tag_name_of_material+" API Value: "+actual_tag_name_of_material);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Tag name of Material is mismatch" +" Excel Value: "+expected_tag_name_of_material+" API Value: "+actual_tag_name_of_material);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Template Name of Material")
    public void user_calls_materials_by_project_api_to_retrive_Template_Name_of_Material() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(61);
    }
    @Then("Validate Template name of Material with excel")
    public void validate_Template_name_of_material_with_excel() {
        
    	String expected_template_name_of_material = excelRow.get("Expected_Value");

        String actual_template_name_of_material = String.valueOf(material.get("template[].name"));
        
        try {
            Assert.assertEquals(actual_template_name_of_material, expected_template_name_of_material);
            System.out.println("✔ PASS - Template name of Material is matched"+" Excel Value: "+ expected_template_name_of_material +" API Value: "+actual_template_name_of_material);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Template name of Material is mismatch"+" Excel Value: "+ expected_template_name_of_material +" API Value: "+actual_template_name_of_material);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Material Title")
    public void user_calls_materials_by_project_api_to_retrive_material_title() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(62);
    }
    @Then("Validate Material Title with excel")
    public void validate_material_title_with_excel() {
        
    	String expected_material_title = excelRow.get("Expected_Value");

        String actual_material_title = String.valueOf(material.get("title"));
        
        try {
            Assert.assertEquals(actual_material_title, expected_material_title);
            System.out.println("✔ PASS - Material Title is matched"+" Excel Value: "+expected_material_title+" API Value: "+actual_material_title);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Material Title is mismatch"+" Excel Value: "+expected_material_title+" API Value: "+actual_material_title);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive name of Responsible Contractor")
    public void user_calls_materials_by_project_api_to_retrive_name_of_responsible_contractor() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(63);
    }
    @Then("Validate name of Responsible Contractor with excel")
    public void validate_name_of_responsible_contractor_with_excel() {
        
    	String expected_name_of_responsible_contractor = excelRow.get("Expected_Value");

        String actual_name_of_responsible_contractor = String.valueOf(material.get("vendor_participants[].name"));
        
        try {
            Assert.assertEquals(actual_name_of_responsible_contractor, expected_name_of_responsible_contractor);
            System.out.println("✔ PASS - Name of Responsible Contractor is matched"+" Excel Value: "+expected_name_of_responsible_contractor+" API Value: "+actual_name_of_responsible_contractor);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Responsible Contractor is mismatch"+" Excel Value: "+expected_name_of_responsible_contractor+" API Value: "+actual_name_of_responsible_contractor);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive warranty")
    public void user_calls_materials_by_project_api_to_retrive_warranty() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(64);
    }
    @Then("Validate warranty with excel")
    public void validate_warranty_with_excel() {
        
    	String expected_warranty = excelRow.get("Expected_Value");

        String actual_warranty = String.valueOf(material.get("warranty"));
        
        try {
            Assert.assertEquals(actual_warranty, expected_warranty);
            System.out.println("✔ PASS - Warranty is matched"+" Excel Value: "+expected_warranty+" API Value: "+actual_warranty);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Warranty is mismatch"+" Excel Value: "+expected_warranty+" API Value: "+actual_warranty);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Workflow Status")
    public void user_calls_materials_by_project_api_to_retrive_workflow_status() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(65);
    }
    @Then("Validate Workflow Status with excel")
    public void validate_workflow_status_with_excel() {
        
    	String expected_workflow_status = excelRow.get("Expected_Value");

        String actual_workflow_status = String.valueOf(material.get("workflow_status"));
        
        try {
            Assert.assertEquals(actual_workflow_status, expected_workflow_status);
            System.out.println("✔ PASS - workflow_status is matched"+" Excel Value: "+expected_workflow_status+" API Value: "+actual_workflow_status);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - workflow_status is mismatch"+" Excel Value: "+expected_workflow_status+" API Value: "+actual_workflow_status);
            throw e;
        }
    	
    }

    
    @Given("user calls Materials by Project API to retrive Name of Milestone one")
    public void user_calls_materials_by_project_api_to_retrive_name_of_milestone_one() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(66);
    }
    @Then("Validate Name of Milestone one  with excel")
    public void validate_name_of_milestone_one_with_excel() {
        
    	String expected_name_of_milestone_one = excelRow.get("Expected_Value");

        String actual_name_of_milestone_one = String.valueOf(material.get("milestones[0].name"));
        
        try {
            Assert.assertEquals(actual_name_of_milestone_one, expected_name_of_milestone_one);
            System.out.println("✔ PASS - Name of Milestone is matched"+" Excel Value: "+expected_name_of_milestone_one+" API Value: "+actual_name_of_milestone_one);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Milestone is mismatch"+" Excel Value: "+expected_name_of_milestone_one+" API Value: "+actual_name_of_milestone_one);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Actual Date for Milestone one")
    public void user_calls_materials_by_project_api_to_retrive_actual_date_for_milestone_one() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(67);
    }
    @Then("Validate Actual Date for Milestone one with excel")
    public void validate_actual_date_for_milestone_one_with_excel() {
        
    	String expected_actual_date_for_milestone_one = excelRow.get("Expected_Value");

        String actual_actual_date_for_milestone_one = String.valueOf(material.get("milestones[0].actual"));
        
        try {
            Assert.assertEquals(actual_actual_date_for_milestone_one, expected_actual_date_for_milestone_one);
            System.out.println("✔ PASS - Actual Date for Milestone is matched"+" Excel Value: "+expected_actual_date_for_milestone_one+" API Value: "+actual_actual_date_for_milestone_one);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Actual Date for Milestone is mismatch"+" Excel Value: "+expected_actual_date_for_milestone_one+" API Value: "+actual_actual_date_for_milestone_one);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Planned Date for Milestone one")
    public void user_calls_materials_by_project_api_to_retrive_planned_date_for_milestone_one() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(68);
    }
    @Then("Validate Planned Date for Milestone one with excel")
    public void validate_planned_date_for_milestone_one_with_excel() {
    	
    	String expected_planned_date_for_milestone_one = excelRow.get("Expected_Value");

        String actual_planned_date_for_milestone_one = String.valueOf(material.get("milestones[0].planned"));
        
        try {
            Assert.assertEquals(actual_planned_date_for_milestone_one, expected_planned_date_for_milestone_one);
            System.out.println("✔ PASS - Planned Date for Milestone one is matched"+" Excel Value: "+expected_planned_date_for_milestone_one+" API Value: "+actual_planned_date_for_milestone_one);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Planned Date for Milestone one is mismatch"+" Excel Value: "+expected_planned_date_for_milestone_one+" API Value: "+actual_planned_date_for_milestone_one);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Projected Date for Milestone one")
    public void user_calls_materials_by_project_api_to_retrive_projected_date_for_milestone_one() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(69);
    }
    @Then("Validate Projected Date for Milestone one with excel")
    public void validate_projected_date_for_milestone_one_with_excel_one() {
        
    	String expected_projected_date_for_milestone_one = excelRow.get("Expected_Value");

        String actual_projected_date_for_milestone_one = String.valueOf(material.get("milestones[0].projected"));
        
        try {
            Assert.assertEquals(actual_projected_date_for_milestone_one, expected_projected_date_for_milestone_one);
            System.out.println("✔ PASS - Projected Date for Milestone one is matched"+" Excel Value: "+expected_projected_date_for_milestone_one+" API Value: "+actual_projected_date_for_milestone_one);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Projected Date for Milestone one is mismatch"+" Excel Value: "+expected_projected_date_for_milestone_one+" API Value: "+actual_projected_date_for_milestone_one);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Sequence number for Milestone one")
    public void user_calls_materials_by_project_api_to_retrive_sequence_number_for_milestone_one() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(70);
    }
    @Then("Validate Sequence number for Milestone one with excel")
    public void validate_sequence_number_for_milestone_one_with_excel() throws Exception {
        
    	String expected_sequence_number_for_milestone_one = excelRow.get("Expected_Value");

        String actual_sequence_number_for_milestone_one = String.valueOf(material.get("milestones[0].sequence_no"));
        
        try {
            Assert.assertEquals(actual_sequence_number_for_milestone_one, expected_sequence_number_for_milestone_one);
            System.out.println("✔ PASS - Sequence number for Milestone one is matched"+" Excel Value: "+expected_sequence_number_for_milestone_one+" API Value: "+actual_sequence_number_for_milestone_one);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Sequence number for Milestone one is mismatch"+" Excel Value: "+expected_sequence_number_for_milestone_one+" API Value: "+actual_sequence_number_for_milestone_one);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Name of Milestone two")
    public void user_calls_materials_by_project_api_to_retrive_name_of_milestone_two() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(71);
    }
    @Then("Validate Name of Milestone two with excel")
    public void validate_name_of_milestone_two_with_excel() {
    	
    	String expected_name_of_milestone_two = excelRow.get("Expected_Value");

        String actual_name_of_milestone_two = String.valueOf(material.get("milestones[1].name"));
        
        try {
            Assert.assertEquals(actual_name_of_milestone_two, expected_name_of_milestone_two);
            System.out.println("✔ PASS - Name of Milestone two is matched"+" Excel Value: "+expected_name_of_milestone_two+" API Value: "+actual_name_of_milestone_two);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Milestone two is mismatch"+" Excel Value: "+expected_name_of_milestone_two+" API Value: "+actual_name_of_milestone_two);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Actual Date for Milestone two")
    public void user_calls_materials_by_project_api_to_retrive_actual_date_for_milestone_two() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(72);
    }
    @Then("Validate Actual Date for Milestone two with excel")
    public void validate_actual_date_for_milestone_with_excel_two() {
        
    	String expected_actual_date_for_milestone_two = excelRow.get("Expected_Value");

        String actual_actual_date_for_milestone_two = String.valueOf(material.get("milestones[1].actual"));
        
        try {
            Assert.assertEquals(actual_actual_date_for_milestone_two, expected_actual_date_for_milestone_two);
            System.out.println("✔ PASS - Actual Date for Milestone two is matched"+" Excel Value: "+expected_actual_date_for_milestone_two+" API Value: "+actual_actual_date_for_milestone_two);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Actual Date for Milestone two is mismatch"+" Excel Value: "+expected_actual_date_for_milestone_two+" API Value: "+actual_actual_date_for_milestone_two);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Planned Date for Milestone two")
    public void user_calls_materials_by_project_api_to_retrive_planned_date_for_milestone_two() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(73);
    }
    @Then("Validate Planned Date for Milestone two with excel")
    public void validate_planned_date_for_milestone_two_with_excel() {
        
    	String expected_planned_date_for_milestone_two = excelRow.get("Expected_Value");

        String actual_planned_date_for_milestone_two = String.valueOf(material.get("milestones[1].planned"));
        
        try {
            Assert.assertEquals(actual_planned_date_for_milestone_two, expected_planned_date_for_milestone_two);
            System.out.println("✔ PASS - Planned Date for Milestone two is matched"+" Excel Value: "+expected_planned_date_for_milestone_two+" API Value: "+actual_planned_date_for_milestone_two);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Planned Date for Milestone two is mismatch"+" Excel Value: "+expected_planned_date_for_milestone_two+" API Value: "+actual_planned_date_for_milestone_two);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Projected Date for Milestone two")
    public void user_calls_materials_by_project_api_to_retrive_projected_date_for_milestone_two() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(74);
    }
    @Then("Validate Projected Date for Milestone two with excel")
    public void validate_projected_date_for_milestone_two_with_excel() {
        
    	String expected_projected_date_for_milestone_two = excelRow.get("Expected_Value");

        String actual_projected_date_for_milestone_two = String.valueOf(material.get("milestones[1].projected"));
        
        try {
            Assert.assertEquals(actual_projected_date_for_milestone_two, expected_projected_date_for_milestone_two);
            System.out.println("✔ PASS - Projected Date for Milestone two is matched"+" Excel Value: "+expected_projected_date_for_milestone_two+" API Value: "+actual_projected_date_for_milestone_two);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Projected Date for Milestone two is mismatch"+" Excel Value: "+expected_projected_date_for_milestone_two+" API Value: "+actual_projected_date_for_milestone_two);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Sequence number for Milestone two")
    public void user_calls_materials_by_project_api_to_retrive_sequence_number_for_milestone_two() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(75);
    }
    @Then("Validate Sequence number for Milestone two with excel")
    public void validate_sequence_number_for_milestone_two_with_excel() {
        
    	String expected_sequence_number_for_milestone_two = excelRow.get("Expected_Value");

        String actual_sequence_number_for_milestone_two = String.valueOf(material.get("milestones[1].sequence_no"));
        
        try {
            Assert.assertEquals(actual_sequence_number_for_milestone_two, expected_sequence_number_for_milestone_two);
            System.out.println("✔ PASS - Sequence number for Milestone two is matched"+" Excel Value: "+expected_sequence_number_for_milestone_two+" API Value: "+actual_sequence_number_for_milestone_two);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Sequence number for Milestone two is mismatch"+" Excel Value: "+expected_sequence_number_for_milestone_two+" API Value: "+actual_sequence_number_for_milestone_two);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Name of Milestone three")
    public void user_calls_materials_by_project_api_to_retrive_name_of_milestone_three() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(76);
    }
    @Then("Validate Name of Milestone three with excel")
    public void validate_name_of_milestone_three_with_excel() {
        
    	String expected_name_of_milestone_three = excelRow.get("Expected_Value");

        String actual_name_of_milestone_three = String.valueOf(material.get("milestones[2].name"));
        
        try {
            Assert.assertEquals(actual_name_of_milestone_three, expected_name_of_milestone_three);
            System.out.println("✔ PASS - Name of Milestone three is matched"+" Excel Value: "+expected_name_of_milestone_three+" API Value: "+actual_name_of_milestone_three);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Milestone three is mismatch"+" Excel Value: "+expected_name_of_milestone_three+" API Value: "+actual_name_of_milestone_three);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Actual Date for Milestone three")
    public void user_calls_materials_by_project_api_to_retrive_actual_date_for_milestone_three() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(77);
    }
    @Then("Validate Actual Date for Milestone three with excel")
    public void validate_actual_date_for_milestone_three_with_excel() {
        
    	String expected_actual_date_for_milestone_three = excelRow.get("Expected_Value");

        String actual_actual_date_for_milestone_three = String.valueOf(material.get("milestones[2].actual"));
        
        try {
            Assert.assertEquals(actual_actual_date_for_milestone_three, expected_actual_date_for_milestone_three);
            System.out.println("✔ PASS - Actual Date for Milestone three is matched"+" Excel Value: "+expected_actual_date_for_milestone_three+" API Value: "+actual_actual_date_for_milestone_three);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Actual Date for Milestone three is mismatch"+" Excel Value: "+expected_actual_date_for_milestone_three+" API Value: "+actual_actual_date_for_milestone_three);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Planned Date for Milestone three")
    public void user_calls_materials_by_project_api_to_retrive_planned_date_for_milestone_three() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(78);
    }
    @Then("Validate Planned Date for Milestone three with excel")
    public void validate_planned_date_for_milestone_three_with_excel() {
       
    	String expected_planned_date_for_milestone_three = excelRow.get("Expected_Value");

        String actual_planned_date_for_milestone_three = String.valueOf(material.get("milestones[2].planned"));
        
        try {
            Assert.assertEquals(actual_planned_date_for_milestone_three,expected_planned_date_for_milestone_three);
            System.out.println("✔ PASS - Planned Date for Milestone three is matched"+" Excel Value: "+expected_planned_date_for_milestone_three+" API Value: "+actual_planned_date_for_milestone_three);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Planned Date for Milestone three is mismatch"+" Excel Value: "+expected_planned_date_for_milestone_three+" API Value: "+actual_planned_date_for_milestone_three);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Projected Date for Milestone three")
    public void user_calls_materials_by_project_api_to_retrive_projected_date_for_milestone_three() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(79);
    }
    @Then("Validate Projected Date for Milestone three with excel")
    public void validate_projected_date_for_milestone_with_excel_three() {
        
    	String expected_projected_date_for_milestone_three = excelRow.get("Expected_Value");

        String actual_projected_date_for_milestone_three = String.valueOf(material.get("milestones[2].projected"));
        
        try {
            Assert.assertEquals(actual_projected_date_for_milestone_three,expected_projected_date_for_milestone_three);
            System.out.println("✔ PASS - Projected Date for Milestone three is matched"+" Excel Value: "+expected_projected_date_for_milestone_three+" API Value: "+actual_projected_date_for_milestone_three);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Projected Date for Milestone three is mismatch"+" Excel Value: "+expected_projected_date_for_milestone_three+" API Value: "+actual_projected_date_for_milestone_three);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Sequence number for Milestone three")
    public void user_calls_materials_by_project_api_to_retrive_sequence_number_for_milestone_three() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(80);
    }
    @Then("Validate Sequence number for Milestone three with excel")
    public void validate_sequence_number_for_milestone_three_with_excel() {
    	
    	String expected_sequence_number_for_milestone_three = excelRow.get("Expected_Value");

        String actual_sequence_number_for_milestone_three = String.valueOf(material.get("milestones[2].sequence_no"));
        
        try {
            Assert.assertEquals(actual_sequence_number_for_milestone_three, expected_sequence_number_for_milestone_three);
            System.out.println("✔ PASS - Sequence number for Milestone three is matched"+" Excel Value: "+expected_sequence_number_for_milestone_three+" API Value: "+actual_sequence_number_for_milestone_three);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Sequence number for Milestone three is mismatch"+" Excel Value: "+expected_sequence_number_for_milestone_three+" API Value: "+actual_sequence_number_for_milestone_three);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Name of Milestone four")
    public void user_calls_materials_by_project_api_to_retrive_name_of_milestone_four() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(81);
    }
    @Then("Validate Name of Milestone four with excel")
    public void validate_name_of_milestone_four_with_excel() {
        
    	String expected_name_of_milestone_four = excelRow.get("Expected_Value");

        String actual_name_of_milestone_four = String.valueOf(material.get("milestones[3].name"));
        
        try {
            Assert.assertEquals(actual_name_of_milestone_four,expected_name_of_milestone_four);
            System.out.println("✔ PASS - Name of Milestone four is matched"+" Excel Value: "+expected_name_of_milestone_four+" API Value: "+actual_name_of_milestone_four);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Milestone four is mismatch"+" Excel Value: "+expected_name_of_milestone_four+" API Value: "+actual_name_of_milestone_four);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Actual Date for Milestone four")
    public void user_calls_materials_by_project_api_to_retrive_actual_date_for_milestone_four() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(82);
    }
    @Then("Validate Actual Date for Milestone four with excel")
    public void validate_actual_date_for_milestone_four_with_excel() {
        
    	String expected_actual_date_for_milestone_four = excelRow.get("Expected_Value");

        String actual_actual_date_for_milestone_four = String.valueOf(material.get("milestones[3].actual"));
        
        try {
            Assert.assertEquals(actual_actual_date_for_milestone_four, expected_actual_date_for_milestone_four);
            System.out.println("✔ PASS - Actual Date for Milestone three four is matched"+" Excel Value: "+expected_actual_date_for_milestone_four+" API Value: "+actual_actual_date_for_milestone_four);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Actual Date for Milestone three four is mismatch"+" Excel Value: "+expected_actual_date_for_milestone_four+" API Value: "+actual_actual_date_for_milestone_four);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Planned Date for Milestone four")
    public void user_calls_materials_by_project_api_to_retrive_planned_date_for_milestone_four() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(83);
    }
    @Then("Validate Planned Date for Milestone four with excel")
    public void validate_planned_date_for_milestone_four_with_excel() {
        
    	String expected_planned_date_for_milestone_four = excelRow.get("Expected_Value");

        String actual_planned_date_for_milestone_four = String.valueOf(material.get("milestones[3].planned"));
        
        try {
            Assert.assertEquals(actual_planned_date_for_milestone_four,expected_planned_date_for_milestone_four);
            System.out.println("✔ PASS - Planned Date for Milestone four is matched"+" Excel Value: "+expected_planned_date_for_milestone_four+" API Value: "+actual_planned_date_for_milestone_four);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Planned Date for Milestone four is mismatch"+" Excel Value: "+expected_planned_date_for_milestone_four+" API Value: "+actual_planned_date_for_milestone_four);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Projected Date for Milestone four")
    public void user_calls_materials_by_project_api_to_retrive_projected_date_for_milestone_four() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(84);
    }
    @Then("Validate Projected Date for Milestone four with excel")
    public void validate_projected_date_for_milestone_four_with_excel() {
    	
    	String expected_projected_date_for_milestone_four = excelRow.get("Expected_Value");

        String actual_projected_date_for_milestone_four = String.valueOf(material.get("milestones[3].projected"));
        
        try {
            Assert.assertEquals(actual_projected_date_for_milestone_four, expected_projected_date_for_milestone_four);
            System.out.println("✔ PASS - Projected Date for Milestone four is matched"+" Excel Value: "+expected_projected_date_for_milestone_four+" API Value: "+actual_projected_date_for_milestone_four);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Projected Date for Milestone four is mismatch"+" Excel Value: "+expected_projected_date_for_milestone_four+" API Value: "+actual_projected_date_for_milestone_four);
            throw e;
        }
    }
    
    @Given("user calls Materials by Project API to retrive Sequence number for Milestone four")
    public void user_calls_materials_by_project_api_to_retrive_sequence_number_for_milestone_four() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(85);
    }
    @Then("Validate Sequence number for Milestone four with excel")
    public void validate_sequence_number_for_milestone_four_with_excel() {
        
    	String expected_sequence_number_for_milestone_four = excelRow.get("Expected_Value");

        String actual_sequence_number_for_milestone_four = String.valueOf(material.get("milestones[3].sequence_no"));
        
        try {
            Assert.assertEquals(actual_sequence_number_for_milestone_four, expected_sequence_number_for_milestone_four);
            System.out.println("✔ PASS - Sequence number for Milestone four is matched"+" Excel Value: "+expected_sequence_number_for_milestone_four+" API Value: "+actual_sequence_number_for_milestone_four);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Sequence number for Milestone four is mismatch"+" Excel Value: "+expected_sequence_number_for_milestone_four+" API Value: "+actual_sequence_number_for_milestone_four);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Duration of Offset one")
    public void user_calls_materials_by_project_api_to_retrive_duration_of_offset_one() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(86);
    }
    @Then("Validate Duration of Offset one with excel")
    public void validate_duration_of_offset_one_with_excel() {
       
    	String expected_duration_of_offset_one = excelRow.get("Expected_Value");

        String actual_duration_of_offset_one = String.valueOf(material.get("offsets[0].duration"));
        
        try {
            Assert.assertEquals(actual_duration_of_offset_one, expected_duration_of_offset_one);
            System.out.println("✔ PASS - Duration of Offset one is matched"+" Excel Value: "+expected_duration_of_offset_one+" API Value: "+actual_duration_of_offset_one);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Duration of Offset one is mismatch"+" Excel Value: "+expected_duration_of_offset_one+" API Value: "+actual_duration_of_offset_one);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Name of Offset one")
    public void user_calls_materials_by_project_api_to_retrive_name_of_offset_one() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(87);
    }
    @Then("Validate Name of Offset one with excel")
    public void validate_name_of_offset_one_with_excel() {
    	
    	String expected_name_of_offset_one = excelRow.get("Expected_Value");

        String actual_name_of_offset_one = String.valueOf(material.get("offsets[0].offset_name"));
        
        try {
            Assert.assertEquals(actual_name_of_offset_one, expected_name_of_offset_one);
            System.out.println("✔ PASS - Name of Offset one is matched"+" Excel Value: "+expected_name_of_offset_one+" API Value: "+actual_name_of_offset_one);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Offset one is mismatch"+" Excel Value: "+expected_name_of_offset_one+" API Value: "+actual_name_of_offset_one);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Duration of Offset two")
    public void user_calls_materials_by_project_api_to_retrive_duration_of_offset_two() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(88);
    }
    @Then("Validate Duration of Offset two with excel")
    public void validate_duration_of_offset_two_with_excel() {
        
    	String expected_duration_of_offset_two = excelRow.get("Expected_Value");

        String actual_duration_of_offset_two = String.valueOf(material.get("offsets[1].duration"));
        
        try {
            Assert.assertEquals(actual_duration_of_offset_two, expected_duration_of_offset_two);
            System.out.println("✔ PASS - Duration of Offset two is matched"+" Excel Value: "+expected_duration_of_offset_two+" API Value: "+actual_duration_of_offset_two);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Duration of Offset two is mismatch"+" Excel Value: "+expected_duration_of_offset_two+" API Value: "+actual_duration_of_offset_two);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Name of Offset two")
    public void user_calls_materials_by_project_api_to_retrive_name_of_offset_two() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(89);
    }
    @Then("Validate Name of Offset two with excel")
    public void validate_name_of_offset_two_with_excel() {
      
    	String expected_name_of_offset_two = excelRow.get("Expected_Value");

        String actual_name_of_offset_two = String.valueOf(material.get("offsets[1].offset_name"));
        
        try {
            Assert.assertEquals(actual_name_of_offset_two, expected_name_of_offset_two);
            System.out.println("✔ PASS - Name of Offset two is matched"+" Excel Value: "+expected_name_of_offset_two+" API Value: "+actual_name_of_offset_two);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Offset two is mismatch"+" Excel Value: "+expected_name_of_offset_two+" API Value: "+actual_name_of_offset_two);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Duration of Offset three")
    public void user_calls_materials_by_project_api_to_retrive_duration_of_offset_three()  throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(90);
    }
    @Then("Validate Duration of Offset three with excel")
    public void validate_duration_of_offset_three_with_excel() {
        
    	String expected_duration_of_offset_three = excelRow.get("Expected_Value");

        String actual_duration_of_offset_three = String.valueOf(material.get("offsets[2].duration"));
        
        try {
            Assert.assertEquals( actual_duration_of_offset_three, expected_duration_of_offset_three);
            System.out.println("✔ PASS - Duration of Offset three is matched"+" Excel Value: "+expected_duration_of_offset_three+" API Value: "+ actual_duration_of_offset_three);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Duration of Offset three is mismatch"+" Excel Value: "+expected_duration_of_offset_three+" API Value: "+ actual_duration_of_offset_three);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Name of Offset three")
    public void user_calls_materials_by_project_api_to_retrive_name_of_offset_three() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(91);
    }
    @Then("Validate Name of Offset three with excel")
    public void validate_name_of_offset_three_with_excel() {

    	String expected_name_of_offset_three = excelRow.get("Expected_Value");

        String actual_name_of_offset_three = String.valueOf(material.get("offsets[2].offset_name"));
        
        try {
            Assert.assertEquals(actual_name_of_offset_three, expected_name_of_offset_three);
            System.out.println("✔ PASS - Name of Offset three is matched"+" Excel Value: "+expected_name_of_offset_three+" API Value: "+actual_name_of_offset_three);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Offset three is mismatch"+" Excel Value: "+expected_name_of_offset_three+" API Value: "+actual_name_of_offset_three);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Duration of Offset four")
    public void user_calls_materials_by_project_api_to_retrive_duration_of_offset_four() throws Exception {
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(92);
    }
    @Then("Validate Duration of Offset four with excel")
    public void validate_duration_of_offset_four_with_excel() {
        
    	String expected_duration_of_offset_four = excelRow.get("Expected_Value");

        String actual_duration_of_offset_four = String.valueOf(material.get("offsets[3].duration"));
        
        try {
            Assert.assertEquals(actual_duration_of_offset_four, expected_duration_of_offset_four);
            System.out.println("✔ PASS - Duration of Offset four is matched"+" Excel Value: "+expected_duration_of_offset_four+" API Value: "+actual_duration_of_offset_four);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Duration of Offset four is mismatch"+" Excel Value: "+expected_duration_of_offset_four+" API Value: "+actual_duration_of_offset_four);
            throw e;
        }
    	
    }
    
    @Given("user calls Materials by Project API to retrive Name of Offset four")
    public void user_calls_materials_by_project_api_to_retrive_name_of_offset_four() throws Exception{
    	// Call your existing method
       	String apiResponse = LoginSteps.validate_materials_data_by_project__API_inputs();
    	System.out.println("The API Response is:"+apiResponse);
   
        // Parse JSON directly
        JSONObject json = new JSONObject(apiResponse);
        JSONArray materials = json.getJSONArray("materials");
        material = materials.getJSONObject(0);

        // Read Excel (first row)
        List<Map<String, String>> excelData =
        		ExcelUtil.readExcel("data/Material_data.xlsx");


        excelRow = excelData.get(93);
    }
    @Then("Validate Name of Offset four with excel")
    public void validate_name_of_offset_four_with_excel() {
    	
    	String expected_name_of_offset_four = excelRow.get("Expected_Value");

        String actual_name_of_offset_four = String.valueOf(material.get("offsets[3].offset_name"));
        
        try {
            Assert.assertEquals(actual_name_of_offset_four, expected_name_of_offset_four);
            System.out.println("✔ PASS - Name of Offset four is matched"+" Excel Value: "+expected_name_of_offset_four+" API Value: "+actual_name_of_offset_four);
        } catch (AssertionError e) {
            System.out.println("✘ FAIL - Name of Offset four is mismatch"+" Excel Value: "+expected_name_of_offset_four+" API Value: "+actual_name_of_offset_four);
            throw e;
        }
    }
    
}
