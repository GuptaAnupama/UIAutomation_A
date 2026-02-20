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

Scenario: Validate material ID
    Given user calls Materials by Project API to retrive Material ID
    Then validate Material ID with excel
 
Scenario: Validate material actual float
    Given user calls Materials by Project API to retrive actual float
    Then validate material actual float with excel

Scenario: Validate Material is deleted
    Given user calls Materials by Project API to retrive Material is deleted
    Then validate Material is deleted with excel
    
Scenario: Validate due date for Material
    Given user calls Materials by Project API to retrive due date for Material
    Then validate due date for Material with excel   

Scenario: Validate final deadline date
    Given user calls Materials by Project API to retrive final deadline date
    Then validate final deadline date with excel  
    
Scenario: Validate last_updated
    Given user calls Materials by Project API to retrive last_updated
    Then validate last_updated with excel       

Scenario: Validate Activity Name
    Given user calls Materials by Project API to retrive Activity Name
    Then validate Activity Name with excel
    
Scenario: Validate Activity Number
    Given user calls Materials by Project API to retrive Activity Number
    Then validate Activity Number with excel            
    
Scenario: Validate Activity End Date
    Given user calls Materials by Project API to retrive Activity End Date
    Then validate Activity End Date with excel     

Scenario: Validate Linked Activity Start Date
    Given user calls Materials by Project API to retrive Linked Activity Start Date
    Then validate Linked Activity Start Date with excel

Scenario: Validate Risk for linked Submittal
    Given user calls Materials by Project API to retrive Risk for linked Submittal
    Then validate Linked Risk for linked Submittal with excel

Scenario: Validate Type for linked Submittal
    Given user calls Materials by Project API to retrive Type for linked Submittal
    Then validate Linked Type for linked Submittal with excel      
    
Scenario: Validate Linked Submittal Title
    Given user calls Materials by Project API to retrive Linked Submittal Title
    Then validate Linked Submittal Title with excel 
    
Scenario: Validate Status for Linked Submittal
    Given user calls Materials by Project API to retrive Status for Linked Submittal
    Then validate Status for Linked Submittal with excel        
  
Scenario: Validate Revision for Linked Submittal
    Given user calls Materials by Project API to retrive Revision for Linked Submittal
    Then validate Revision for Linked Submittal with excel

Scenario: Validate Name of Milestone 1 for Linked Submittal
    Given user calls Materials by Project API to retrive Name of Milestone one for Linked Submittal
    Then validate Name of Milestone one for Linked Submittal with excel
    
Scenario: Validate Planned date of Milestone 1 for Linked Submittal
    Given user calls Materials by Project API to retrive Planned date of Milestone one for Linked Submittal
    Then validate Planned date of Milestone one for Linked Submittal with excel   
    
Scenario: Validate Projected date of Milestone 1 for Linked Submittal
   Given user calls Materials by Project API to retrive Projected date of Milestone one for Linked Submittal
   Then validate Projected date of Milestone one for Linked Submittal with excel
    
Scenario: Validate Sequence number of Milestone 1 for Linked Submittal
    Given user calls Materials by Project API to retrive Sequence number of Milestone one for Linked Submittal
    Then validate Sequence number of Milestone one for Linked Submittal with excel

Scenario: Validate Name of Milestone 2 for Linked Submittal
    Given user calls Materials by Project API to retrive Name of Milestone two for Linked Submittal
    Then validate Name of Milestone two for Linked Submittal with excel 
 
Scenario: Validate Planned date of Milestone 2 for Linked Submittal
    Given user calls Materials by Project API to retrive Planned date of Milestone two for Linked Submittal
    Then validate Planned date of Milestone two for Linked Submittal with excel
    
Scenario: Validate Projected date of Milestone 2 for Linked Submittal
     Given user calls Materials by Project API to retrive Projected date of Milestone two for Linked Submittal
     Then Validate Projected date of Milestone two for Linked Submittal with excel

Scenario: Validate Sequence number of Milestone 2 for Linked Submittal
     Given user calls Materials by Project API to retrive Sequence number of Milestone two for Linked Submittal
     Then Validate Sequence number of Milestone two for Linked Submittal with excel

Scenario: Validate Name of Milestone 3 for Linked Submittal
Given user calls Materials by Project API to retrive Name of Milestone three for Linked Submittal
Then Validate Name of Milestone three for Linked Submittal with excel

Scenario: Validate Planned date of Milestone 3 for Linked Submittal
Given user calls Materials by Project API to retrive Planned date of Milestone three for Linked Submittal
Then Validate Planned date of Milestone three for Linked Submittal with excel

Scenario: Validate Projected date of Milestone 3 for Linked Submittal
Given user calls Materials by Project API to retrive Projected date of Milestone three for Linked Submittal
Then Validate Projected date of Milestone three for Linked Submittal with excel

Scenario: Validate Sequence number of Milestone 3 for Linked Submittal
Given user calls Materials by Project API to retrive Sequence number of Milestone three for Linked Submittal
Then Validate Sequence number of Milestone three for Linked Submittal with excel

Scenario: Validate Name of Milestone 4 for Linked Submittal
Given user calls Materials by Project API to retrive Name of Milestone four for Linked Submittal
Then Validate Name of Milestone four for Linked Submittal with excel

Scenario: Validate Planned date of Milestone 4 for Linked Submittal
Given user calls Materials by Project API to retrive Planned date of Milestone four for Linked Submittal
Then Validate Planned date of Milestone four for Linked Submittal with excel

Scenario: Validate Projected date of Milestone 4 for Linked Submittal
Given user calls Materials by Project API to retrive Projected date of Milestone four for Linked Submittal
Then Validate Projected date of Milestone four for Linked Submittal with excel

Scenario: Validate Sequence number of Milestone 4 for Linked Submittal
Given user calls Materials by Project API to retrive Sequence number of Milestone four for Linked Submittal
Then Validate Sequence number of Milestone four for Linked Submittal with excel

Scenario: Validate Name of Milestone 5 for Linked Submittal
Given user calls Materials by Project API to retrive Name of Milestone five for Linked Submittal
Then Validate Name of Milestone five for Linked Submittal with excel

Scenario: Validate Planned date of Milestone 5 for Linked Submittal
Given user calls Materials by Project API to retrive Planned date of Milestone five for Linked Submittal
Then Validate Planned date of Milestone five for Linked Submittal with excel

Scenario: Validate Projected date of Milestone 5 for Linked Submittal
Given user calls Materials by Project API to retrive Projected date of Milestone five for Linked Submittal
Then Validate Projected date of Milestone five for Linked Submittal with excel

Scenario: Validate Sequence number of Milestone 5 for Linked Submittal
Given user calls Materials by Project API to retrive Sequence number of Milestone five for Linked Submittal
Then Validate Sequence number of Milestone five for Linked Submittal with excel

Scenario: Validate Actual Float for Linked Submittal
Given user calls Materials by Project API to retrive Actual Float for Linked Submittal
Then Validate Actual Float for Linked Submittal with excel

Scenario: Validate Spec section number of Linked Submittal
Given user calls Materials by Project API to retrive Spec section number of Linked Submittal
Then Validate Spec section number of Linked Submittal with excel

Scenario: Validate workflow status of Linked Submittal
Given user calls Materials by Project API to retrive workflow status of Linked Submittal
Then Validate workflow status of Linked Submittal with excel

Scenario: Validate assigned Manufacturer
Given user calls Materials by Project API to retrive assigned Manufacturer
Then Validate assigned Manufacturer with excel

Scenario: Validate Material Size
Given user calls Materials by Project API to retrive Material Size
Then Validate Material Size with excel

Scenario: Validate Workflow state of Material
Given user calls Materials by Project API to retrive Workflow state of Material
Then Validate Workflow state of Material with excel

Scenario: Validate Next Action for Material
Given user calls Materials by Project API to retrive Next Action for Material
Then Validate Next Action for Material with excel

Scenario: Validate next Planned Deadline
Given user calls Materials by Project API to retrive next Planned Deadline
Then Validate next Planned Deadline with excel

Scenario: Validate Material Number
Given user calls Materials by Project API to retrive Material Number
Then Validate Material Number with excel

Scenario: Validate part number
Given user calls Materials by Project API to retrive part number
Then Validate part number with excel

Scenario: Validate Planned Float
Given user calls Materials by Project API to retrive Planned Float
Then Validate Planned Float with excel

Scenario: Validate Project ID
Given user calls Materials by Project API to retrive Project ID
Then Validate Project ID with excel

Scenario: Validate name of Project Location
Given user calls Materials by Project API to retrive name of Project Location
Then Validate name of Project Location with excel

Scenario: Validate Projected Last Milestone Date
Given user calls Materials by Project API to retrive Projected Last Milestone Date
Then sValidate Projected Last Milestone Date with excel

Scenario: Validate Purchase order
Given user calls Materials by Project API to retrive Purchase order
Then Validate Purchase order with excel

Scenario: Validate quantity of Material
Given user calls Materials by Project API to retrive quantity of Material
Then Validate quantity of Material with excel

Scenario: Validate Quantity unit of Material
Given user calls Materials by Project API to retrive Quantity unit of Material
Then Validate Quantity unit of Material with excel

Scenario: Validate Responsible contractor Name
Given user calls Materials by Project API to retrive Responsible contractor Name
Then Validate Responsible contractor Name with excel

Scenario: Validate Risk for Material
Given user calls Materials by Project API to retrive Risk for Material
Then Validate Risk for Material with excel

Scenario: Validate Sequence ID of Material
Given user calls Materials by Project API to retrive Sequence ID of Material
Then Validate Sequence ID of Material with excel

Scenario: Validate Serial number of Material
Given user calls Materials by Project API to retrive Serial number of Material
Then Validate Serial number of Material with excel

Scenario: Validate Shipping location name for Material
Given user calls Materials by Project API to retrive Shipping location name for Material
Then Validate Shipping location name for Material with excel

Scenario: Validate  Material size unit
Given user calls Materials by Project API to retrive  Material size unit
Then Validate  Material size unit with excel

Scenario: Validate Spec Section Name
Given user calls Materials by Project API to retrive Spec Section Name
Then Validate Spec Section Name with excel

Scenario: Validate Spec section number
Given user calls Materials by Project API to retrive Spec section number
Then Validate Spec section number with excel

Scenario: Validate tag name of Material
Given user calls Materials by Project API to retrive tag name of Material
Then Validate tag name of Material with excel

Scenario: Validate Template Name of Material
Given user calls Materials by Project API to retrive Template Name of Material
Then Validate Template Name of Material with excel

Scenario: Validate Material Title
Given user calls Materials by Project API to retrive Material Title
Then Validate Material Title with excel

Scenario: Validate name of Responsible Contractor
Given user calls Materials by Project API to retrive name of Responsible Contractor
Then Validate name of Responsible Contractor with excel

Scenario: Validate warranty
Given user calls Materials by Project API to retrive warranty
Then Validate warranty with excel

Scenario: Validate Workflow Status
Given user calls Materials by Project API to retrive Workflow Status
Then Validate Workflow Status with excel

Scenario: Validate Name of Milestone 1 
Given user calls Materials by Project API to retrive Name of Milestone one
Then Validate Name of Milestone one  with excel

Scenario: Validate Actual Date for Milestone 1
Given user calls Materials by Project API to retrive Actual Date for Milestone one 
Then Validate Actual Date for Milestone one with excel

Scenario: Validate Planned Date for Milestone 1
Given user calls Materials by Project API to retrive Planned Date for Milestone one
Then Validate Planned Date for Milestone one with excel

Scenario: Validate Projected Date for Milestone 1
Given user calls Materials by Project API to retrive Projected Date for Milestone one
Then Validate Projected Date for Milestone one with excel

Scenario: Validate Sequence number for Milestone 1
Given user calls Materials by Project API to retrive Sequence number for Milestone one
Then Validate Sequence number for Milestone one with excel

Scenario: Validate Name of Milestone 2
Given user calls Materials by Project API to retrive Name of Milestone two
Then Validate Name of Milestone two with excel

Scenario: Validate Actual Date for Milestone 2
Given user calls Materials by Project API to retrive Actual Date for Milestone two
Then Validate Actual Date for Milestone two with excel

Scenario: Validate Planned Date for Milestone 2
Given user calls Materials by Project API to retrive Planned Date for Milestone two
Then Validate Planned Date for Milestone two with excel

Scenario: Validate Projected Date for Milestone 2
Given user calls Materials by Project API to retrive Projected Date for Milestone two
Then Validate Projected Date for Milestone two with excel

Scenario: Validate Sequence number for Milestone 2
Given user calls Materials by Project API to retrive Sequence number for Milestone two
Then Validate Sequence number for Milestone two with excel

Scenario: Validate Name of Milestone 3
Given user calls Materials by Project API to retrive Name of Milestone three
Then Validate Name of Milestone three with excel

Scenario: Validate Actual Date for Milestone 3
Given user calls Materials by Project API to retrive Actual Date for Milestone three
Then Validate Actual Date for Milestone three with excel

Scenario: Validate Planned Date for Milestone 3
Given user calls Materials by Project API to retrive Planned Date for Milestone three
Then Validate Planned Date for Milestone three with excel

Scenario: Validate Projected Date for Milestone 3
Given user calls Materials by Project API to retrive Projected Date for Milestone three
Then Validate Projected Date for Milestone three with excel

Scenario: Validate Sequence number for Milestone 3
Given user calls Materials by Project API to retrive Sequence number for Milestone three
Then Validate Sequence number for Milestone three with excel

Scenario: Validate Name of Milestone 4
Given user calls Materials by Project API to retrive Name of Milestone four
Then Validate Name of Milestone four with excel

Scenario: Validate Actual Date for Milestone 4
Given user calls Materials by Project API to retrive Actual Date for Milestone four
Then Validate Actual Date for Milestone four with excel

Scenario: Validate Planned Date for Milestone 4
Given user calls Materials by Project API to retrive Planned Date for Milestone four
Then Validate Planned Date for Milestone four with excel

Scenario: Validate Projected Date for Milestone 4
Given user calls Materials by Project API to retrive Projected Date for Milestone four
Then Validate Projected Date for Milestone four with excel

Scenario: Validate Sequence number for Milestone 4
Given user calls Materials by Project API to retrive Sequence number for Milestone four
Then Validate Sequence number for Milestone four with excel

Scenario: Validate Duration of Offset 1
Given user calls Materials by Project API to retrive Duration of Offset one
Then Validate Duration of Offset one with excel

Scenario: Validate Name of Offset 1
Given user calls Materials by Project API to retrive Name of Offset one
Then Validate Name of Offset one with excel

Scenario: Validate Duration of Offset 2
Given user calls Materials by Project API to retrive Duration of Offset two
Then Validate Duration of Offset two with excel

Scenario: Validate Name of Offset 2
Given user calls Materials by Project API to retrive Name of Offset two
Then Validate Name of Offset two with excel

Scenario: Validate Duration of Offset 3
Given user calls Materials by Project API to retrive Duration of Offset three
Then Validate Duration of Offset three with excel

Scenario: Validate Name of Offset 3
Given user calls Materials by Project API to retrive Name of Offset three
Then Validate Name of Offset three with excel

Scenario: Validate Duration of Offset 4
Given user calls Materials by Project API to retrive Duration of Offset four
Then Validate Duration of Offset four with excel

Scenario: Validate Name of Offset 4
Given user calls Materials by Project API to retrive Name of Offset four
Then Validate Name of Offset four with excel






