Feature: Get material API response schema validation for on material

Scenario Outline: Verify Happy Flow for Getmaterials by Project API
  Given User has login credentials
  When User sends POST request with "<client_id>" and "<client_secret>"
  Then API should return status code 200
  And store access token into one variable
  #And Execue get materials by project API
  #And create Materials by subscription API inputs
  

Examples:
  | client_id | client_secret |
  | 2ina3burm9fuoq0ubh0sk6vmd9  | 1boa9vun22f8nqsuqrk7d5fo11h1knqobhq55k597gcpoqjst05 |

#Scenario: Validate material ID
#    Given user calls Materials by Project API to retrive Material ID
#    Then validate Material ID with excel
 
#Scenario: Validate material actual float
#    Given user calls Materials by Project API to retrive actual float
#    Then validate material actual float with excel

#Scenario: Validate Material is deleted
#    Given user calls Materials by Project API to retrive Material is deleted
#    Then validate Material is deleted with excel
    
#Scenario: Validate due date for Material
#    Given user calls Materials by Project API to retrive due date for Material
#    Then validate due date for Material with excel   

#Scenario: Validate final deadline date
#    Given user calls Materials by Project API to retrive final deadline date
#    Then validate final deadline date with excel  
    
#Scenario: Validate last_updated
#    Given user calls Materials by Project API to retrive last_updated
#    Then validate last_updated with excel       

#Scenario: Validate Activity Name
#    Given user calls Materials by Project API to retrive Activity Name
#    Then validate Activity Name with excel
    
#Scenario: Validate Activity Number
#    Given user calls Materials by Project API to retrive Activity Number
#    Then validate Activity Number with excel            
    
#Scenario: Validate Activity End Date
#    Given user calls Materials by Project API to retrive Activity End Date
#    Then validate Activity End Date with excel     

#Scenario: Validate Linked Activity Start Date
#    Given user calls Materials by Project API to retrive Linked Activity Start Date
#    Then validate Linked Activity Start Date with excel

#Scenario: Validate Risk for linked Submittal
#    Given user calls Materials by Project API to retrive Risk for linked Submittal
#    Then validate Linked Risk for linked Submittal with excel

#Scenario: Validate Type for linked Submittal
#    Given user calls Materials by Project API to retrive Type for linked Submittal
#    Then validate Linked Type for linked Submittal with excel      
    
#Scenario: Validate Linked Submittal Title
#    Given user calls Materials by Project API to retrive Linked Submittal Title
#    Then validate Linked Submittal Title with excel 
    
#Scenario: Validate Status for Linked Submittal
#    Given user calls Materials by Project API to retrive Status for Linked Submittal
#    Then validate Status for Linked Submittal with excel        
  
#Scenario: Validate Revision for Linked Submittal
#    Given user calls Materials by Project API to retrive Revision for Linked Submittal
#    Then validate Revision for Linked Submittal with excel

#Scenario: Validate Name of Milestone 1 for Linked Submittal
#    Given user calls Materials by Project API to retrive Name of Milestone one for Linked Submittal
#    Then validate Name of Milestone one for Linked Submittal with excel
    
#Scenario: Validate Planned date of Milestone 1 for Linked Submittal
#    Given user calls Materials by Project API to retrive Planned date of Milestone one for Linked Submittal
#    Then validate Planned date of Milestone one for Linked Submittal with excel   
    
#Scenario: Validate Projected date of Milestone 1 for Linked Submittal
#    Given user calls Materials by Project API to retrive Projected date of Milestone one for Linked Submittal
#    Then validate Projected date of Milestone one for Linked Submittal with excel
    
#Scenario: Validate Sequence number of Milestone 1 for Linked Submittal
#    Given user calls Materials by Project API to retrive Sequence number of Milestone one for Linked Submittal
#    Then validate Sequence number of Milestone one for Linked Submittal with excel

#Scenario: Validate Name of Milestone 2 for Linked Submittal
#    Given user calls Materials by Project API to retrive Name of Milestone two for Linked Submittal
#    Then validate Name of Milestone two for Linked Submittal with excel 
 
#Scenario: Validate Planned date of Milestone 2 for Linked Submittal
#    Given user calls Materials by Project API to retrive Planned date of Milestone two for Linked Submittal
#    Then validate Planned date of Milestone two for Linked Submittal with excel
    
#Scenario: Validate Projected date of Milestone 2 for Linked Submittal
#     Given user calls Materials by Project API to retrive Projected date of Milestone two for Linked Submittal
#     Then Validate Projected date of Milestone two for Linked Submittal with excel

#Scenario: Validate Sequence number of Milestone 2 for Linked Submittal
#     Given user calls Materials by Project API to retrive Sequence number of Milestone two for Linked Submittal
#     Then Validate Sequence number of Milestone two for Linked Submittal with excel

#Scenario: Validate Name of Milestone 3 for Linked Submittal
#Given user calls Materials by Project API to retrive Name of Milestone three for Linked Submittal
#Then Validate Name of Milestone three for Linked Submittal with excel

#Scenario: Validate Planned date of Milestone 3 for Linked Submittal
#Given user calls Materials by Project API to retrive Planned date of Milestone three for Linked Submittal
#Then Validate Planned date of Milestone three for Linked Submittal with excel

#Scenario: Validate Projected date of Milestone 3 for Linked Submittal
#Given user calls Materials by Project API to retrive Projected date of Milestone three for Linked Submittal
#Then Validate Projected date of Milestone three for Linked Submittal with excel

#Scenario: Validate Sequence number of Milestone 3 for Linked Submittal
#Given user calls Materials by Project API to retrive Sequence number of Milestone three for Linked Submittal
#Then Validate Sequence number of Milestone three for Linked Submittal with excel

#Scenario: Validate Name of Milestone 4 for Linked Submittal
#Given user calls Materials by Project API to retrive Name of Milestone four for Linked Submittal
#Then Validate Name of Milestone four for Linked Submittal with excel

#Scenario: Validate Planned date of Milestone 4 for Linked Submittal
#Given user calls Materials by Project API to retrive Planned date of Milestone four for Linked Submittal
#Then Validate Planned date of Milestone four for Linked Submittal with excel

#Scenario: Validate Projected date of Milestone 4 for Linked Submittal
#Given user calls Materials by Project API to retrive Projected date of Milestone four for Linked Submittal
#Then Validate Projected date of Milestone four for Linked Submittal with excel

Scenario: Validate Sequence number of Milestone 4 for Linked Submittal
Given user calls Materials by Project API to retrive Sequence number of Milestone four for Linked Submittal
Then Validate Sequence number of Milestone four for Linked Submittal with excel



