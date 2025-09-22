package com.citi.automation.bdd.hooks;

import com.citi.automation.bdd.config.TestContext;
import com.citi.automation.core.reporting.AllureManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class TestHooks {
    
    private final TestContext testContext;
    
    public TestHooks(TestContext testContext) {
        this.testContext = testContext;
    }
    
    @Before
    public void beforeScenario(Scenario scenario) {
        AllureManager.logStep("Starting scenario: " + scenario.getName());
    }
    
    @After
    public void afterScenario(Scenario scenario) {
        AllureManager.logStep("Completed scenario: " + scenario.getName() + " - Status: " + scenario.getStatus());
        
        if (scenario.isFailed()) {
            AllureManager.logError("Scenario failed: " + scenario.getName(), null);
        }
        
        testContext.cleanup();
    }
}
