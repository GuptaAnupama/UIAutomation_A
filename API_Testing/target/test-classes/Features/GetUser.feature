Feature: Get Material API Testing

Scenario Outline: Verify the login API
  Given User has login credentials
  When User sends POST request with "<email>" and "<password>"
  Then API should return status code 200
  And store token and Subscription ID into one variable


Examples:
  | email | password |
  | amol@constructivIQ.com  | Edcrfv@1234567 |
  
  Scenario: Verify the Subscription Exchange API
And create Subscription Exchange API inputs
And Execute the Subscription Exchange API
Then Subscription Exchange API should return status code 200

Scenario: Verify the project API
And create project API inputs
#And Execute the project API
#Then Project API should return status code 200

Scenario: Verify the Project Exchange API
And create Project Exchange API inputs

Scenario: Verify the Materials by Project API
And create Materials by Project API inputs
And Validate the Count list of materials in a Project
  