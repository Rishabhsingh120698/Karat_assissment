
package com.discover.authorization.bdd.steps;

import java.math.BigDecimal;
import java.math.RoundingMode;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CashTenderSteps {

    private BigDecimal saleAmount;
    private BigDecimal amountTendered;
    private BigDecimal changeDue;

    private String outcome;

    @Given("the sale amount is {double} INR")
    public void saleAmountIs(double amount) {

        saleAmount = money(amount);
    }

    @When("the customer tenders {double} INR")
    public void customerTenders(double amount) {

        amountTendered = money(amount);

        if (amountTendered.compareTo(saleAmount) < 0) {

            outcome = "INSUFFICIENT";

        } else {

            outcome = "COMPLETED";

            changeDue = amountTendered.subtract(saleAmount);
        }
    }

    @Then("the cash sale should be completed")
    public void saleShouldBeCompleted() {

        assertEquals("COMPLETED", outcome);
    }

    @Then("the change due should be {double} INR")
    public void changeDueShouldBe(double expected) {

        assertNotNull(changeDue);

        assertEquals(
                0,
                changeDue.compareTo(money(expected))
        );
    }

    @Then("the cash sale should be rejected because tender is insufficient")
    public void saleShouldBeRejected() {

        assertEquals("INSUFFICIENT", outcome);
    }

    private BigDecimal money(double value) {

        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
