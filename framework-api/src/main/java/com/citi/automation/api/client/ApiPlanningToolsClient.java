package com.citi.automation.api.client;

import com.citi.automation.core.client.PlanningToolsClient;
import com.citi.automation.core.client.PlanningToolsClient.*;
import com.citi.automation.core.config.ConfigManager;
import com.citi.automation.core.reporting.AllureManager;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class ApiPlanningToolsClient implements PlanningToolsClient {
    
    private static final Logger logger = LoggerFactory.getLogger(ApiPlanningToolsClient.class);
    private final String baseUrl;
    
    public ApiPlanningToolsClient() {
        this.baseUrl = ConfigManager.getConfig().baseUrl();
        RestAssured.baseURI = baseUrl;
        RestAssured.requestSpecification = RestAssured.given()
            .header("User-Agent", ConfigManager.getConfig().userAgent())
            .header("Content-Type", "application/json");
    }
    
    @Override
    public CalculationResult calculateRetirement(RetirementInput input) {
        AllureManager.logStep("API: Calculating retirement for age " + input.getAge());
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("age", input.getAge());
        requestBody.put("income", input.getIncome());
        requestBody.put("savings", input.getSavings());
        requestBody.put("contributionPercent", input.getContributionPercent());
        
        try {
            Response response = RestAssured.given()
                .body(requestBody)
                .post("/api/retirement/calculate");
            
            if (response.getStatusCode() == 200) {
                Map<String, Object> resultData = response.jsonPath().getMap("$");
                return new CalculationResult(true, 
                    response.jsonPath().getString("result"), 
                    resultData, null);
            } else {
                return new CalculationResult(false, null, null, 
                    "API returned status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            logger.warn("API endpoint not available, this is expected for future implementation", e);
            return new CalculationResult(false, null, null, 
                "API not implemented yet - " + e.getMessage());
        }
    }
    
    @Override
    public CalculationResult calculateSocialSecurity(SocialSecurityInput input) {
        AllureManager.logStep("API: Calculating social security for age " + input.getCurrentAge());
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("currentAge", input.getCurrentAge());
        requestBody.put("annualEarnings", input.getAnnualEarnings());
        requestBody.put("retirementAge", input.getRetirementAge());
        
        try {
            Response response = RestAssured.given()
                .body(requestBody)
                .post("/api/social-security/calculate");
            
            if (response.getStatusCode() == 200) {
                Map<String, Object> resultData = response.jsonPath().getMap("$");
                return new CalculationResult(true, 
                    response.jsonPath().getString("result"), 
                    resultData, null);
            } else {
                return new CalculationResult(false, null, null, 
                    "API returned status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            logger.warn("API endpoint not available, this is expected for future implementation", e);
            return new CalculationResult(false, null, null, 
                "API not implemented yet - " + e.getMessage());
        }
    }
    
    @Override
    public CalculationResult calculateProtectedIncome(ProtectedIncomeInput input) {
        return createNotImplementedResult("Protected Income API");
    }
    
    @Override
    public CalculationResult calculateCreditCardPayoff(CreditCardInput input) {
        return createNotImplementedResult("Credit Card Payoff API");
    }
    
    @Override
    public CalculationResult calculateStudentLoanPayoff(StudentLoanInput input) {
        return createNotImplementedResult("Student Loan Payoff API");
    }
    
    @Override
    public CalculationResult calculatePurchaseGoal(PurchaseGoalInput input) {
        return createNotImplementedResult("Purchase Goal API");
    }
    
    @Override
    public CalculationResult calculateExperienceGoal(ExperienceGoalInput input) {
        return createNotImplementedResult("Experience Goal API");
    }
    
    @Override
    public boolean navigateToCalculator(String calculatorName) {
        AllureManager.logStep("API: Navigation not applicable for API client");
        return true;
    }
    
    @Override
    public boolean verifyDisclaimer() {
        AllureManager.logStep("API: Disclaimer verification not applicable for API client");
        return true;
    }
    
    @Override
    public void cleanup() {
        AllureManager.logStep("API: Cleanup completed");
    }
    
    private CalculationResult createNotImplementedResult(String apiName) {
        logger.info("{} not implemented yet - placeholder for future API endpoints", apiName);
        return new CalculationResult(false, null, null, 
            apiName + " not implemented yet - placeholder for future API endpoints");
    }
}
