
Feature: POS cash tender calculation

  As a cashier
  I want the POS to calculate change correctly
  So that the cash drawer records the correct net sale amount

  Scenario: Complete a cash sale and calculate change
    Given the sale amount is 750.00 INR
    When the customer tenders 1000.00 INR
    Then the cash sale should be completed
    And the change due should be 250.00 INR

  Scenario: Reject a cash tender that is less than the sale amount
    Given the sale amount is 750.00 INR
    When the customer tenders 700.00 INR
    Then the cash sale should be rejected because tender is insufficient
