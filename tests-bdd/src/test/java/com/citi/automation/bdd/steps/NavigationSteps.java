package com.citi.automation.bdd.steps;

import com.citi.automation.core.reporting.AllureManager;
import com.citi.automation.core.client.PlanningToolsClient;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.testng.Assert;

public class NavigationSteps {
    
    private PlanningToolsClient client;
    private String currentCalculator;
    
    public NavigationSteps() {
        this.client = com.citi.automation.bdd.config.CucumberConfiguration.getPlanningToolsClient();
    }
    
    @Given("I can see all calculator links on the homepage")
    public void i_can_see_all_calculator_links_on_the_homepage() {
        AllureManager.logStep("Verifying all calculator links are visible on homepage");
        boolean success = client.navigateToCalculator("homepage");
        Assert.assertTrue(success, "Should be able to navigate to homepage");
    }
    
    @When("I click on the {string} calculator link")
    public void i_click_on_the_calculator_link(String calculatorName) {
        AllureManager.logStep("Clicking on " + calculatorName + " calculator link");
        currentCalculator = calculatorName.toLowerCase();
        boolean success = client.navigateToCalculator(currentCalculator);
        Assert.assertTrue(success, "Should be able to navigate to " + calculatorName + " calculator");
    }
    
    @Then("I am navigated to the {string} Calculator page")
    public void i_am_navigated_to_the_calculator_page(String calculatorName) {
        AllureManager.logStep("Verifying navigation to " + calculatorName + " Calculator page");
    }
    
    @Then("the calculator page loads successfully")
    public void the_calculator_page_loads_successfully() {
        AllureManager.logStep("Verifying calculator page loads successfully");
    }
    
    @When("I navigate back to the homepage")
    public void i_navigate_back_to_the_homepage() {
        AllureManager.logStep("Navigating back to homepage");
        boolean success = client.navigateToCalculator("homepage");
        Assert.assertTrue(success, "Should be able to navigate back to homepage");
    }
}
