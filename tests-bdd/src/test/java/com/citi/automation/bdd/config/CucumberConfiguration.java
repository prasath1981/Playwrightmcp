package com.citi.automation.bdd.config;

import com.citi.automation.core.client.PlanningToolsClient;
import com.citi.automation.core.config.ConfigManager;
import com.citi.automation.ui.client.UiPlanningToolsClient;
import com.citi.automation.api.client.ApiPlanningToolsClient;
import io.cucumber.java.Before;

public class CucumberConfiguration {
    
    private static PlanningToolsClient planningToolsClient;
    
    @Before(order = 0)
    public void setUp() {
        if (planningToolsClient == null) {
            String clientType = System.getProperty("client", "ui");
            
            if ("api".equalsIgnoreCase(clientType)) {
                planningToolsClient = new ApiPlanningToolsClient();
            } else {
                planningToolsClient = new UiPlanningToolsClient();
            }
        }
    }
    
    public static PlanningToolsClient getPlanningToolsClient() {
        return planningToolsClient;
    }
}
