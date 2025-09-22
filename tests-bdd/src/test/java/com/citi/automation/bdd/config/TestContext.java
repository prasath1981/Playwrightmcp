package com.citi.automation.bdd.config;

import com.citi.automation.api.client.ApiPlanningToolsClient;
import com.citi.automation.core.config.ConfigManager;
import com.citi.automation.core.client.PlanningToolsClient;
import com.citi.automation.ui.client.UiPlanningToolsClient;

public class TestContext {
    
    private PlanningToolsClient planningToolsClient;
    
    public PlanningToolsClient getPlanningToolsClient() {
        if (planningToolsClient == null) {
            String clientType = ConfigManager.getConfig().clientType();
            
            if ("api".equalsIgnoreCase(clientType)) {
                planningToolsClient = new ApiPlanningToolsClient();
            } else {
                planningToolsClient = new UiPlanningToolsClient();
            }
        }
        return planningToolsClient;
    }
    
    public void cleanup() {
        if (planningToolsClient != null) {
            planningToolsClient.cleanup();
            planningToolsClient = null;
        }
    }
}
