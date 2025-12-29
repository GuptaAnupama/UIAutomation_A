Feature: Get Material API Testing

Scenario Outline: Verify the login API
Given User has login credentials
When User sends POST request with "<email>" and "<password>"
Then API should return status code 200
And store token and Subscription ID into one variable
#And update the result file

Examples:
  | email | password |
  | amol@constructivIQ.com  | Edcrfv@1234567 |
  
  
 Scenario Outline: Validate login API with multiple data sets
    Given user prepares login request with "<rowNumber>"
    When user calls login API
    Then user validates status code

    Examples:
      | rowNumber |
      | 1 |
      | 2 |
      | 3 |
      | 4 |
      | 5 |
      | 6 |  

Scenario: Verify  the health API
And create Health API inputs
And Execute the health API
Then Health API should return status code 200

Scenario: Verify the Subscription Exchange API
And create Subscription Exchange API inputs
And Execute the Subscription Exchange API
Then Subscription Exchange API should return status code 200

Scenario: Verify the project API
And create project API inputs
And Execute the project API
Then Project API should return status code 200

Scenario: Verify the Project Exchange API
And create Project Exchange API inputs
And Execute the Project Exchange API
Then Project Exchange API should return status code 200

Scenario: Verify the Materials by Project API
And create Materials by Project API inputs
And Execute the Materials by Project API
Then Materials by Project API should return status code 200

Scenario: Verify the Materials by Subscription API
And create Materials by Subscription API inputs
And Execute the Materials by Subscription API
Then Materials by Subscription API should return status code 200


  
  

