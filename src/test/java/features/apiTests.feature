Feature: Backend API Automation Tests

  Scenario: Case1 - Login with invalid credentials
    Given user sends POST request to login with invalid credentials
    Then user should see message "Invalid credentials"

  Scenario: Case2 - Create agency without authentication
    Given user sends POST request to create agency without token
    Then user should see message "Please authenticate"

  Scenario: Case3 - Login, Create agency, then GetById and validate values
    Given user logs in with valid credentials and stores token
    When user creates a new agency using token and stores agency id
    Then user fetches agency by id and validates created data
