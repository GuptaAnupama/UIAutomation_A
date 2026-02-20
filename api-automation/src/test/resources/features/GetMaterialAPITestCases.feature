Feature: Get Material API Testing Test Cases 



Scenario Outline: Verify Happy Flow for Getmaterials by Project API
  Given User has login credentials
  When User sends POST request with "<client_id>" and "<client_secret>"
  Then API should return status code 200
  And store access token into one variable
  And Execue get materials by project API
  #And create Materials by subscription API inputs
  

Examples:
  | client_id | client_secret |
  | 1tnggm8k0rtj2k1mk91tonlu38  | 11ffrpbl52nq3kf7mgpsoq58m54jkt7hd5nn32ff208l8fdog45f |
  
Scenario: Verify the Materials count Project API
And Validate the Count list of materials in a Project  
  
Scenario: Verify API response if Bearer Token is Expired
Given Validate API response if Bearer Token is Expired  
  
Scenario: Verify API response if Bearer Token is Incorrect
Given Validate API response if Bearer Token is Incorrect

Scenario Outline: Verify API response for different limits
  Given Validate API response if limit is <limit>
Examples:
  | limit |
  | 0     |
  | 25    |
  | 100   |


#Scenario: Verify API response if Project ID is Blank
#Given Validate API response if Project ID is Blank

#Scenario: Verify API response if Project ID is Incorrect
#Given Validate API response if Project ID is Incorrect

#Scenario: Verify API response if updated_since is STRING
#Given Validate API response if updated_since is STRING

#Scenario: Verify API response if updated_since is Incorrect DATE
#Given Validate API response if updated_since is Incorrect DATE

#Scenario: Verify API response if updated_since is Blank
#Given Validate API response if updated_since is Blank  

#Scenario: Verify API response if Offset is Blank
#Given Validate API response if Offset is Blank

#Scenario: Verify API response if Offset is Incorrect
#Given Validate API response if Offset is Incorrect
 
  
  
  
  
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
                            