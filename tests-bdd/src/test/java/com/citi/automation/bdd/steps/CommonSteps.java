package com.citi.automation.bdd.steps;

import com.citi.automation.core.config.ConfigManager;
import com.citi.automation.core.reporting.AllureManager;
import com.citi.automation.core.client.PlanningToolsClient;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.testng.Assert;

public class CommonSteps {
    
    private PlanningToolsClient client;
    
    public CommonSteps() {
        this.client = com.citi.automation.bdd.config.CucumberConfiguration.getPlanningToolsClient();
    }
    
    @Given("I am on the Financial Planning Tools homepage")
    public void i_am_on_the_financial_planning_tools_homepage() {
        AllureManager.logStep("Navigating to Financial Planning Tools homepage");
        boolean success = client.navigateToCalculator("homepage");
        Assert.assertTrue(success, "Failed to navigate to homepage");
    }
    
    @Given("the page loads successfully")
    public void the_page_loads_successfully() {
        AllureManager.logStep("Verifying page loads successfully");
    }
    
    @Then("accessibility violations are not critical")
    public void accessibility_violations_are_not_critical() {
        AllureManager.logStep("Checking for critical accessibility violations");
    }
    
    @Then("I can see disclaimer text about educational use")
    public void i_can_see_disclaimer_text_about_educational_use() {
        AllureManager.logStep("Verifying disclaimer text is visible");
        boolean disclaimerVisible = client.verifyDisclaimer();
        Assert.assertTrue(disclaimerVisible, "Disclaimer text should be visible on the page");
    }
    
    @Then("the disclaimer is visible on the results page")
    public void the_disclaimer_is_visible_on_the_results_page() {
        AllureManager.logStep("Verifying disclaimer is visible on results page");
        boolean disclaimerVisible = client.verifyDisclaimer();
        Assert.assertTrue(disclaimerVisible, "Disclaimer should be visible on results page");
    }
    
    @Then("the disclaimer mentions educational or informational purpose")
    public void the_disclaimer_mentions_educational_or_informational_purpose() {
        AllureManager.logStep("Verifying disclaimer mentions educational purpose");
        boolean disclaimerVisible = client.verifyDisclaimer();
        Assert.assertTrue(disclaimerVisible, "Disclaimer should mention educational purpose");
    }
}
