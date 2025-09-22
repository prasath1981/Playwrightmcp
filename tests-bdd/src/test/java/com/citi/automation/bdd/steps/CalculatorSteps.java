package com.citi.automation.bdd.steps;

import com.citi.automation.core.reporting.AllureManager;
import com.citi.automation.core.client.PlanningToolsClient;
import com.citi.automation.core.client.PlanningToolsClient.*;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.testng.Assert;

public class CalculatorSteps {
    
    private PlanningToolsClient client;
    private CalculationResult lastResult;
    private CalculationResult previousResult;
    
    public CalculatorSteps() {
        this.client = com.citi.automation.bdd.config.CucumberConfiguration.getPlanningToolsClient();
    }
    
    @Given("I open the Purchase Goal Calculator")
    public void i_open_the_purchase_goal_calculator() {
        AllureManager.logStep("Opening Purchase Goal Calculator");
        boolean success = client.navigateToCalculator("purchase-goal");
        Assert.assertTrue(success, "Failed to navigate to Purchase Goal Calculator");
    }
    
    @Given("I open the Experience Goal Calculator")
    public void i_open_the_experience_goal_calculator() {
        AllureManager.logStep("Opening Experience Goal Calculator");
        boolean success = client.navigateToCalculator("experience-goal");
        Assert.assertTrue(success, "Failed to navigate to Experience Goal Calculator");
    }
    
    @Given("I open the Pay Off Credit Cards Calculator")
    public void i_open_the_pay_off_credit_cards_calculator() {
        AllureManager.logStep("Opening Pay Off Credit Cards Calculator");
        boolean success = client.navigateToCalculator("pay-off-credit-cards");
        Assert.assertTrue(success, "Failed to navigate to Pay Off Credit Cards Calculator");
    }
    
    @Given("I open the Pay Off Student Loans Calculator")
    public void i_open_the_pay_off_student_loans_calculator() {
        AllureManager.logStep("Opening Pay Off Student Loans Calculator");
        boolean success = client.navigateToCalculator("pay-off-student-loans");
        Assert.assertTrue(success, "Failed to navigate to Pay Off Student Loans Calculator");
    }
    
    @When("I enter current balance {double}, interest rate {double}%, minimum payment {double}")
    public void i_enter_credit_card_data(double currentBalance, double interestRate, double minimumPayment) {
        AllureManager.logStep(String.format("Entering credit card data: balance=%.0f, rate=%.1f%%, payment=%.0f", 
            currentBalance, interestRate, minimumPayment));
        
        CreditCardInput input = new CreditCardInput(currentBalance, interestRate, minimumPayment);
        lastResult = client.calculateCreditCardPayoff(input);
    }
    
    @When("I enter loan balance {double}, interest rate {double}%, monthly payment {double}")
    public void i_enter_student_loan_data(double loanBalance, double interestRate, double monthlyPayment) {
        AllureManager.logStep(String.format("Entering student loan data: balance=%.0f, rate=%.1f%%, payment=%.0f", 
            loanBalance, interestRate, monthlyPayment));
        
        StudentLoanInput input = new StudentLoanInput(loanBalance, interestRate, monthlyPayment);
        lastResult = client.calculateStudentLoanPayoff(input);
    }
    
    @Then("I see the payoff timeline calculation")
    public void i_see_the_payoff_timeline_calculation() {
        AllureManager.logStep("Verifying payoff timeline calculation is displayed");
        Assert.assertNotNull(lastResult, "Calculation result should not be null");
        Assert.assertTrue(lastResult.isSuccess(), "Calculation should be successful: " + lastResult.getErrorMessage());
    }
    
    @Then("the result contains non-empty values")
    public void the_result_contains_non_empty_values() {
        AllureManager.logStep("Verifying result contains non-empty values");
        Assert.assertNotNull(lastResult, "Result should not be null");
        Assert.assertTrue(lastResult.isSuccess(), "Result should be successful");
        Assert.assertNotNull(lastResult.getResultText(), "Result text should not be null");
        Assert.assertFalse(lastResult.getResultText().trim().isEmpty(), "Result text should not be empty");
    }
    
    @When("I enter target amount {double}, current savings {double}, monthly contribution {double}")
    public void i_enter_purchase_goal_data(double targetAmount, double currentSavings, double monthlyContribution) {
        AllureManager.logStep(String.format("Entering purchase goal data: target=%.0f, savings=%.0f, contribution=%.0f", 
            targetAmount, currentSavings, monthlyContribution));
        
        PurchaseGoalInput input = new PurchaseGoalInput(targetAmount, currentSavings, monthlyContribution);
        lastResult = client.calculatePurchaseGoal(input);
    }
    
    @Then("I see the timeline to purchase calculation")
    public void i_see_the_timeline_to_purchase_calculation() {
        AllureManager.logStep("Verifying timeline to purchase calculation is displayed");
        Assert.assertNotNull(lastResult, "Calculation result should not be null");
        Assert.assertTrue(lastResult.isSuccess(), "Calculation should be successful: " + lastResult.getErrorMessage());
    }
    
    @When("I enter goal type {string}, estimated cost {double}, timeframe {int} years")
    public void i_enter_experience_goal_data(String goalType, double estimatedCost, int timeframe) {
        AllureManager.logStep(String.format("Entering experience goal data: type=%s, cost=%.0f, timeframe=%d years", 
            goalType, estimatedCost, timeframe));
        
        ExperienceGoalInput input = new ExperienceGoalInput(goalType, estimatedCost, timeframe);
        lastResult = client.calculateExperienceGoal(input);
    }
    
    @Then("I see the goal outcome summary")
    public void i_see_the_goal_outcome_summary() {
        AllureManager.logStep("Verifying goal outcome summary is displayed");
        Assert.assertNotNull(lastResult, "Calculation result should not be null");
        Assert.assertTrue(lastResult.isSuccess(), "Calculation should be successful: " + lastResult.getErrorMessage());
    }
}
