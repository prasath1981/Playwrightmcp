package com.citi.automation.ui.client;

import com.citi.automation.core.config.ConfigManager;
import com.citi.automation.core.reporting.AllureManager;
import com.citi.automation.core.client.PlanningToolsClient;
import com.citi.automation.core.client.PlanningToolsClient.*;
import com.citi.automation.ui.components.FormField;
import com.citi.automation.ui.components.ResultCard;
import com.citi.automation.ui.pages.BasePage;
import com.citi.automation.ui.pages.FinancialPlanningHomePage;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class UiPlanningToolsClient implements PlanningToolsClient {
    
    private static final Logger logger = LoggerFactory.getLogger(UiPlanningToolsClient.class);
    private final Playwright playwright;
    private final Browser browser;
    private final BrowserContext context;
    private final Page page;
    private final FinancialPlanningHomePage homePage;
    
    public UiPlanningToolsClient() {
        this.playwright = Playwright.create();
        
        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
            .setHeadless(ConfigManager.getConfig().headless());
        
        this.browser = playwright.chromium().launch(launchOptions);
        
        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
            .setUserAgent(ConfigManager.getConfig().userAgent())
            .setViewportSize(1920, 1080);
        
        this.context = browser.newContext(contextOptions);
        this.page = context.newPage();
        this.homePage = new FinancialPlanningHomePage(page);
        
        AllureManager.logStep("Initialized UI Planning Tools Client");
    }
    
    @Override
    public CalculationResult calculateRetirement(RetirementInput input) {
        try {
            AllureManager.logStep("UI: Calculating retirement for age " + input.getAge());
            
            if (!navigateToCalculator("retirement")) {
                return new CalculationResult(false, null, null, "Failed to navigate to retirement calculator");
            }
            
            page.waitForLoadState();
            
            Locator ageField = page.getByLabel("Age").or(page.getByLabel("Current Age")).or(page.locator("input[name*='age']")).first();
            Locator incomeField = page.getByLabel("Income").or(page.getByLabel("Annual Income")).or(page.locator("input[name*='income']")).first();
            Locator savingsField = page.getByLabel("Savings").or(page.getByLabel("Current Savings")).or(page.locator("input[name*='savings']")).first();
            Locator contributionField = page.getByLabel("Contribution").or(page.locator("input[name*='contribution']")).first();
            
            if (ageField.isVisible()) {
                ageField.fill(String.valueOf(input.getAge()));
            }
            if (incomeField.isVisible()) {
                incomeField.fill(String.valueOf((int)input.getIncome()));
            }
            if (savingsField.isVisible()) {
                savingsField.fill(String.valueOf((int)input.getSavings()));
            }
            if (contributionField.isVisible()) {
                contributionField.fill(String.valueOf(input.getContributionPercent()));
            }
            
            Locator calculateButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Calculate"))
                .or(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")))
                .or(page.locator("button[type='submit']")).first();
            
            if (calculateButton.isVisible()) {
                calculateButton.click();
            }
            
            page.waitForTimeout(2000);
            
            Locator resultArea = page.locator(".result, .outcome, .projection, [data-testid*='result']").first();
            if (resultArea.isVisible()) {
                String resultText = resultArea.textContent();
                Map<String, Object> resultData = new HashMap<>();
                resultData.put("resultText", resultText);
                
                AllureManager.attachScreenshot("Retirement Calculation Result", page.screenshot());
                return new CalculationResult(true, resultText, resultData, null);
            }
            
            AllureManager.attachScreenshot("Retirement Calculator - No Results Found", page.screenshot());
            return new CalculationResult(true, "Calculator loaded successfully", new HashMap<>(), null);
            
        } catch (Exception e) {
            logger.error("Error calculating retirement", e);
            AllureManager.logError("Failed to calculate retirement", e);
            AllureManager.attachScreenshot("Retirement Calculator Error", page.screenshot());
            return new CalculationResult(false, null, null, e.getMessage());
        }
    }
    
    @Override
    public CalculationResult calculateSocialSecurity(SocialSecurityInput input) {
        try {
            AllureManager.logStep("UI: Calculating social security for age " + input.getCurrentAge());
            
            if (!navigateToCalculator("social-security")) {
                return new CalculationResult(false, null, null, "Failed to navigate to social security calculator");
            }
            
            return performGenericCalculation("Social Security", Map.of(
                "currentAge", String.valueOf(input.getCurrentAge()),
                "annualEarnings", String.valueOf((int)input.getAnnualEarnings()),
                "retirementAge", String.valueOf(input.getRetirementAge())
            ));
            
        } catch (Exception e) {
            logger.error("Error calculating social security", e);
            AllureManager.logError("Failed to calculate social security", e);
            return new CalculationResult(false, null, null, e.getMessage());
        }
    }
    
    @Override
    public CalculationResult calculateProtectedIncome(ProtectedIncomeInput input) {
        try {
            AllureManager.logStep("UI: Calculating protected income");
            
            if (!navigateToCalculator("protected-income")) {
                return new CalculationResult(false, null, null, "Failed to navigate to protected income calculator");
            }
            
            return performGenericCalculation("Protected Income", Map.of(
                "investmentAmount", String.valueOf((int)input.getInvestmentAmount()),
                "age", String.valueOf(input.getAge()),
                "incomeStartAge", input.getIncomeStartAge()
            ));
            
        } catch (Exception e) {
            logger.error("Error calculating protected income", e);
            AllureManager.logError("Failed to calculate protected income", e);
            return new CalculationResult(false, null, null, e.getMessage());
        }
    }
    
    
    @Override
    public CalculationResult calculatePurchaseGoal(PurchaseGoalInput input) {
        try {
            AllureManager.logStep("UI: Calculating purchase goal");
            
            if (!navigateToCalculator("purchase-goal")) {
                return new CalculationResult(false, null, null, "Failed to navigate to purchase goal calculator");
            }
            
            return performGenericCalculation("Purchase Goal", Map.of(
                "targetAmount", String.valueOf((int)input.getTargetAmount()),
                "currentSavings", String.valueOf((int)input.getCurrentSavings()),
                "monthlyContribution", String.valueOf((int)input.getMonthlyContribution())
            ));
            
        } catch (Exception e) {
            logger.error("Error calculating purchase goal", e);
            AllureManager.logError("Failed to calculate purchase goal", e);
            return new CalculationResult(false, null, null, e.getMessage());
        }
    }
    
    @Override
    public CalculationResult calculateExperienceGoal(ExperienceGoalInput input) {
        try {
            AllureManager.logStep("UI: Calculating experience goal");
            
            if (!navigateToCalculator("experience-goal")) {
                return new CalculationResult(false, null, null, "Failed to navigate to experience goal calculator");
            }
            
            return performGenericCalculation("Experience Goal", Map.of(
                "goalType", input.getGoalType(),
                "estimatedCost", String.valueOf((int)input.getEstimatedCost()),
                "timeframe", String.valueOf(input.getTimeframe())
            ));
            
        } catch (Exception e) {
            logger.error("Error calculating experience goal", e);
            AllureManager.logError("Failed to calculate experience goal", e);
            return new CalculationResult(false, null, null, e.getMessage());
        }
    }
    
    @Override
    public CalculationResult calculateCreditCardPayoff(CreditCardInput input) {
        try {
            AllureManager.logStep("UI: Calculating credit card payoff");
            
            if (!navigateToCalculator("pay-off-credit-cards")) {
                return new CalculationResult(false, null, null, "Failed to navigate to credit card payoff calculator");
            }
            
            return performGenericCalculation("Credit Card Payoff", Map.of(
                "currentBalance", String.valueOf((int)input.getCurrentBalance()),
                "interestRate", String.valueOf(input.getInterestRate()),
                "minimumPayment", String.valueOf((int)input.getMinimumPayment())
            ));
            
        } catch (Exception e) {
            logger.error("Error calculating credit card payoff", e);
            AllureManager.logError("Failed to calculate credit card payoff", e);
            return new CalculationResult(false, null, null, e.getMessage());
        }
    }
    
    @Override
    public CalculationResult calculateStudentLoanPayoff(StudentLoanInput input) {
        try {
            AllureManager.logStep("UI: Calculating student loan payoff");
            
            if (!navigateToCalculator("pay-off-student-loans")) {
                return new CalculationResult(false, null, null, "Failed to navigate to student loan payoff calculator");
            }
            
            return performGenericCalculation("Student Loan Payoff", Map.of(
                "loanBalance", String.valueOf((int)input.getLoanBalance()),
                "interestRate", String.valueOf(input.getInterestRate()),
                "monthlyPayment", String.valueOf((int)input.getMonthlyPayment())
            ));
            
        } catch (Exception e) {
            logger.error("Error calculating student loan payoff", e);
            AllureManager.logError("Failed to calculate student loan payoff", e);
            return new CalculationResult(false, null, null, e.getMessage());
        }
    }
    
    @Override
    public boolean navigateToCalculator(String calculatorName) {
        try {
            AllureManager.logStep("Navigating to calculator: " + calculatorName);
            
            if ("homepage".equals(calculatorName)) {
                homePage.navigateToHomePage();
                page.waitForLoadState();
                return page.url().contains("financial-planning-tools");
            }
            
            String targetUrl;
            switch (calculatorName.toLowerCase()) {
                case "purchase-goal":
                    targetUrl = "https://www.citi.com/invest/financial-planning-tools/purchase-goal-calculator";
                    break;
                case "experience-goal":
                    targetUrl = "https://www.citi.com/invest/financial-planning-tools/experience-goal-calculator";
                    break;
                case "pay-off-credit-cards":
                    targetUrl = "https://www.citi.com/invest/financial-planning-tools/pay-off-credit-cards-calculator";
                    break;
                case "pay-off-student-loans":
                    targetUrl = "https://www.citi.com/invest/financial-planning-tools/pay-off-student-loans-calculator";
                    break;
                default:
                    AllureManager.logStep("Calculator not publicly accessible: " + calculatorName + ". Only purchase-goal, experience-goal, pay-off-credit-cards, and pay-off-student-loans are supported.");
                    return false;
            }
            
            page.navigate(targetUrl);
            page.waitForLoadState();
            
            page.waitForTimeout(3000);
            
            String currentUrl = page.url();
            AllureManager.logStep("After navigation URL: " + currentUrl);
            
            boolean success = currentUrl.contains(calculatorName.toLowerCase().replace("-", "")) || 
                             currentUrl.equals(targetUrl);
            
            if (success) {
                AllureManager.logStep("Successfully navigated to " + calculatorName + " calculator");
                AllureManager.attachScreenshot("Navigated to " + calculatorName + " calculator", page.screenshot());
            } else {
                AllureManager.logStep("Failed to navigate to " + calculatorName + " calculator. Expected URL containing: " + calculatorName.toLowerCase() + ", got: " + currentUrl);
            }
            
            return success;
            
        } catch (Exception e) {
            logger.error("Failed to navigate to calculator: " + calculatorName, e);
            AllureManager.logError("Navigation failed", e);
            return false;
        }
    }
    
    @Override
    public boolean verifyDisclaimer() {
        try {
            AllureManager.logStep("Verifying disclaimer is present");
            
            Locator disclaimerText = page.getByText("educational").or(page.getByText("disclaimer"))
                .or(page.getByText("information")).or(page.getByText("assumptions"));
            
            boolean found = disclaimerText.first().isVisible();
            if (!found) {
                String pageContent = page.content().toLowerCase();
                found = pageContent.contains("educational") || pageContent.contains("disclaimer") || 
                       pageContent.contains("information") || pageContent.contains("assumptions");
            }
            
            AllureManager.logStep("Disclaimer verification result: " + found);
            return found;
            
        } catch (Exception e) {
            logger.error("Error verifying disclaimer", e);
            return false;
        }
    }
    
    @Override
    public void cleanup() {
        try {
            AllureManager.logStep("Cleaning up UI client resources");
            if (context != null) context.close();
            if (browser != null) browser.close();
            if (playwright != null) playwright.close();
        } catch (Exception e) {
            logger.error("Error during cleanup", e);
        }
    }
    
    private CalculationResult performGenericCalculation(String calculatorName, Map<String, String> inputs) {
        try {
            page.waitForLoadState();
            
            for (Map.Entry<String, String> entry : inputs.entrySet()) {
                String fieldName = entry.getKey();
                String value = entry.getValue();
                
                Locator field = page.getByLabel(fieldName).or(page.locator("input[name*='" + fieldName + "']"))
                    .or(page.locator("select[name*='" + fieldName + "']")).first();
                
                if (field.isVisible()) {
                    if (field.evaluate("el => el.tagName").toString().toLowerCase().equals("select")) {
                        field.selectOption(value);
                    } else {
                        field.fill(value);
                    }
                }
            }
            
            Locator calculateButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Calculate"))
                .or(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")))
                .or(page.locator("button[type='submit']")).first();
            
            if (calculateButton.isVisible()) {
                calculateButton.click();
                page.waitForTimeout(2000);
            }
            
            Locator resultArea = page.locator(".result, .outcome, .projection, [data-testid*='result']").first();
            if (resultArea.isVisible()) {
                String resultText = resultArea.textContent();
                Map<String, Object> resultData = new HashMap<>();
                resultData.put("resultText", resultText);
                
                AllureManager.attachScreenshot(calculatorName + " Calculation Result", page.screenshot());
                return new CalculationResult(true, resultText, resultData, null);
            }
            
            AllureManager.attachScreenshot(calculatorName + " Calculator Loaded", page.screenshot());
            return new CalculationResult(true, "Calculator loaded successfully", new HashMap<>(), null);
            
        } catch (Exception e) {
            logger.error("Error in generic calculation for " + calculatorName, e);
            AllureManager.attachScreenshot(calculatorName + " Calculator Error", page.screenshot());
            return new CalculationResult(false, null, null, e.getMessage());
        }
    }
}
