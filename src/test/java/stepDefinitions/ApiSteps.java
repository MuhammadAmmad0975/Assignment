package stepDefinitions;

import io.cucumber.java.en.*;
import io.restassured.response.Response;
import utils.BaseTest;
import utils.Config;
import utils.TestData;

import static org.junit.Assert.*;

public class ApiSteps extends BaseTest {

    Response response;
    String token;
    int agencyId;

    String createdName;
    String createdAddress;
    String createdPhone;
    String createdEmail;

    // Case 1
    @Given("user sends POST request to login with invalid credentials")
    public void user_sends_post_request_to_login_with_invalid_credentials() {

        String payload = "{\n" +
                "  \"email\": \"" + TestData.INVALID_EMAIL + "\",\n" +
                "  \"password\": \"" + TestData.INVALID_PASSWORD + "\"\n" +
                "}";

        response = request.body(payload)
                .post(Config.LOGIN_ENDPOINT);

        System.out.println("Case1 Response: " + response.asString());
    }

    @Then("user should see message {string}")
    public void user_should_see_message(String expectedMessage) {

        String actualMessage = response.jsonPath().getString("message");
        assertEquals(expectedMessage, actualMessage);
    }

    // Case 2
    @Given("user sends POST request to create agency without token")
    public void user_sends_post_request_to_create_agency_without_token() {

        String payload = "{\n" +
                "  \"name\": \"" + TestData.AGENCY_NAME + "\",\n" +
                "  \"address\": \"" + TestData.AGENCY_ADDRESS + "\",\n" +
                "  \"phone\": \"" + TestData.AGENCY_PHONE + "\",\n" +
                "  \"email\": \"" + TestData.AGENCY_EMAIL + "\"\n" +
                "}";

        response = request.body(payload)
                .post(Config.CREATE_AGENCY_ENDPOINT);

        System.out.println("Case2 Response: " + response.asString());
    }

    // Case 3
    @Given("user logs in with valid credentials and stores token")
    public void user_logs_in_with_valid_credentials_and_stores_token() {

        String payload = "{\n" +
                "  \"email\": \"" + TestData.VALID_EMAIL + "\",\n" +
                "  \"password\": \"" + TestData.VALID_PASSWORD + "\"\n" +
                "}";

        response = request.body(payload)
                .post(Config.LOGIN_ENDPOINT);

        token = response.jsonPath().getString("tokens.access.token");

        assertNotNull("Token is null, login failed!", token);

        System.out.println("Token: " + token);
    }

    @When("user creates a new agency using token and stores agency id")
    public void user_creates_a_new_agency_using_token_and_stores_agency_id() {

        createdName = TestData.AGENCY_NAME;
        createdAddress = TestData.AGENCY_ADDRESS;
        createdPhone = TestData.AGENCY_PHONE;
        createdEmail = TestData.AGENCY_EMAIL;

        String payload = "{\n" +
                "  \"name\": \"" + createdName + "\",\n" +
                "  \"address\": \"" + createdAddress + "\",\n" +
                "  \"phone\": \"" + createdPhone + "\",\n" +
                "  \"email\": \"" + createdEmail + "\"\n" +
                "}";

        response = request.header("Authorization", "Bearer " + token)
                .body(payload)
                .post(Config.CREATE_AGENCY_ENDPOINT);

        agencyId = response.jsonPath().getInt("agency.id");

        assertTrue("Agency ID is invalid!", agencyId > 0);

        System.out.println("Created Agency ID: " + agencyId);
        System.out.println("Create Response: " + response.asString());
    }

    @Then("user fetches agency by id and validates created data")
    public void user_fetches_agency_by_id_and_validates_created_data() {

        response = request.header("Authorization", "Bearer " + token)
                .get(Config.GET_BY_ID_ENDPOINT + agencyId);

        System.out.println("GetById Response: " + response.asString());


        String actualName = response.jsonPath().getString("response.name");
        String actualAddress = response.jsonPath().getString("response.address");
        String actualPhone = response.jsonPath().getString("response.phone");
        String actualEmail = response.jsonPath().getString("response.email");


        assertEquals(createdName, actualName);
        assertEquals(createdAddress, actualAddress);
        assertEquals(createdPhone, actualPhone);
        assertEquals(createdEmail, actualEmail);

        System.out.println("Data Validation Successful!");
    }
}
