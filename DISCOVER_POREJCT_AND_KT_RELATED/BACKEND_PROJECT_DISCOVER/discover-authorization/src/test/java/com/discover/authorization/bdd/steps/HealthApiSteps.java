
package com.discover.authorization.bdd.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class HealthApiSteps {

    private Response response;

    @Given("the Discover application is running")
    public void theDiscoverApplicationIsRunning() {

        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 8080;
    }

    @When("I request the application health endpoint")
    public void iRequestTheApplicationHealthEndpoint() {

        response = RestAssured
                .given()
                .when()
                .get("/actuator/health");
    }

    @Then("the health API should return status code {int}")
    public void theHealthApiShouldReturnStatusCode(int expectedStatus) {

        assertNotNull(response);

        assertEquals(
                expectedStatus,
                response.getStatusCode()
        );
    }

    @Then("the application health status should be {string}")
    public void theApplicationHealthStatusShouldBe(String expectedStatus) {

        String actualStatus = response
                .jsonPath()
                .getString("status");

        assertEquals(expectedStatus, actualStatus);
    }
}
