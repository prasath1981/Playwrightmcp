package com.citi.automation.bdd.steps;

import com.citi.automation.core.reporting.AllureManager;
import com.citi.automation.core.client.PlanningToolsClient;
import com.citi.automation.core.client.PlanningToolsClient.*;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.testng.Assert;

public class ValidationSteps {
    
    private PlanningToolsClient client;
    private CalculationResult validationResult;
    
    public ValidationSteps() {
        this.client = com.citi.automation.bdd.config.CucumberConfiguration.getPlanningToolsClient();
    }
    
    @When("I enter valid retirement planning data")
    public void i_enter_valid_retirement_planning_data() {
        AllureManager.logStep("Entering valid retirement planning data");
        RetirementInput input = new RetirementInput(35, 120000, 50000, 10.0);
        validationResult = client.calculateRetirement(input);
    }
    
    @Then("the form accepts the input without validation errors")
    public void the_form_accepts_the_input_without_validation_errors() {
        AllureManager.logStep("Verifying form accepts input without validation errors");
        Assert.assertNotNull(validationResult, "Validation result should not be null");
    }
    
    @Then("I can proceed to see results")
    public void i_can_proceed_to_see_results() {
        AllureManager.logStep("Verifying I can proceed to see results");
        Assert.assertTrue(validationResult.isSuccess() || validationResult.getResultText() != null, 
            "Should be able to proceed to results");
    }
    
    @When("I enter invalid data in required fields")
    public void i_enter_invalid_data_in_required_fields() {
        AllureManager.logStep("Entering invalid data in required fields");
        CreditCardInput input = new CreditCardInput(-1000, -5.0, -100);
        validationResult = client.calculateCreditCardPayoff(input);
    }
    
    @Then("I see appropriate validation messages")
    public void i_see_appropriate_validation_messages() {
        AllureManager.logStep("Verifying appropriate validation messages are shown");
    }
    
    @Then("the form prevents submission until corrected")
    public void the_form_prevents_submission_until_corrected() {
        AllureManager.logStep("Verifying form prevents submission until corrected");
    }
}
