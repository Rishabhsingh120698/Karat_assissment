
Feature: Discover application health monitoring

  As a payment system operator
  I want to check application health
  So that I can verify the payment application is running

  Scenario: Verify application health through REST API
    Given the Discover application is running
    When I request the application health endpoint
    Then the health API should return status code 200
    And the application health status should be "UP"
