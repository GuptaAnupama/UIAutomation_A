Feature: Get Material API Testing Test Cases 



Scenario Outline: Verify Happy Flow for Getmaterials by Project API
  Given User has login credentials
  When User sends POST request with "<email>" and "<password>"
  Then API should return status code 200
  And store token and Subscription ID into one variable
  And create Subscription Exchange API inputs
  And Execute the Subscription Exchange API
  Then Subscription Exchange API should return status code 200
  And create project API inputs
  And create Project Exchange API inputs
  And create Materials by Project API inputs

Examples:
  | email | password |
  | amol@constructivIQ.com  | Edcrfv@1234567 |
  
Scenario: Verify the Materials count Project API
And Validate the Count list of materials in a Project  
  
Scenario: Verify API response if Bearer Token is Expired
Given Validate API response if Bearer Token is Expired  
  
Scenario: Verify API response if Bearer Token is Incorrect
Given Validate API response if Bearer Token is Incorrect

Scenario: Verify API response if limit = 0
Given Validate API response if limit = 0

Scenario: Verify API response if limit = 25
Given Validate API response if limit = 25

Scenario: Verify API response if limit = 500
Given Validate API response if limit = 500

Scenario: Verify API response if Project ID is Blank
Given Validate API response if Project ID is Blank

Scenario: Verify API response if Project ID is Incorrect
Given Validate API response if Project ID is Incorrect

Scenario: Verify API response if updated_since is STRING
Given Validate API response if updated_since is STRING

Scenario: Verify API response if updated_since is Incorrect DATE
Given Validate API response if updated_since is Incorrect DATE

Scenario: Verify API response if updated_since is Blank
Given Validate API response if updated_since is Blank  

Scenario: Verify API response if Offset is Blank
Given Validate API response if Offset is Blank

Scenario: Verify API response if Offset is Incorrect
Given Validate API response if Offset is Incorrect
 
  
  
  
  
#Scenario: Verify the Subscription Exchange API
#And store token and Subscription ID into one variable
#And create Subscription Exchange API inputs
#And Execute the Subscription Exchange API


#Scenario: Verify the project API
#And create project API inputs
#And Execute the project API
#Then Project API should return status code 200

#Scenario: Verify the Project Exchange API
#And create Project Exchange API inputs

#Scenario: Verify the Materials count Project API
#And Validate the Count list of materials in a Project
                            