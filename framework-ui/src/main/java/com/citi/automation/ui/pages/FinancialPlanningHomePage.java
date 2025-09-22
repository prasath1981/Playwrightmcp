package com.citi.automation.ui.pages;

import com.citi.automation.core.config.ConfigManager;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class FinancialPlanningHomePage extends BasePage {
    
    private final Locator retirementCalculatorLink;
    private final Locator socialSecurityCalculatorLink;
    private final Locator protectedIncomeCalculatorLink;
    private final Locator longTermCareCalculatorLink;
    private final Locator emergencyFundCalculatorLink;
    private final Locator purchaseGoalCalculatorLink;
    private final Locator experienceGoalCalculatorLink;
    
    public FinancialPlanningHomePage(Page page) {
        super(page);
        this.retirementCalculatorLink = page.locator("[devinid='19']");
        this.socialSecurityCalculatorLink = page.locator("[devinid='21']");
        this.protectedIncomeCalculatorLink = page.locator("[devinid='37']");
        this.longTermCareCalculatorLink = page.locator("[devinid='33']");
        this.emergencyFundCalculatorLink = page.locator("[devinid='29']");
        this.purchaseGoalCalculatorLink = page.locator("[devinid='39']");
        this.experienceGoalCalculatorLink = page.locator("[devinid='41']");
    }
    
    public void navigateToHomePage() {
        navigateTo(ConfigManager.getConfig().baseUrl());
    }
    
    public void clickRetirementCalculator() {
        scrollToElement(retirementCalculatorLink);
        clickElement(retirementCalculatorLink);
    }
    
    public void clickSocialSecurityCalculator() {
        scrollToElement(socialSecurityCalculatorLink);
        clickElement(socialSecurityCalculatorLink);
    }
    
    public void clickProtectedIncomeCalculator() {
        scrollToElement(protectedIncomeCalculatorLink);
        clickElement(protectedIncomeCalculatorLink);
    }
    
    public void clickLongTermCareCalculator() {
        scrollToElement(longTermCareCalculatorLink);
        clickElement(longTermCareCalculatorLink);
    }
    
    public void clickEmergencyFundCalculator() {
        scrollToElement(emergencyFundCalculatorLink);
        clickElement(emergencyFundCalculatorLink);
    }
    
    public void clickPurchaseGoalCalculator() {
        scrollToElement(purchaseGoalCalculatorLink);
        clickElement(purchaseGoalCalculatorLink);
    }
    
    public void clickExperienceGoalCalculator() {
        scrollToElement(experienceGoalCalculatorLink);
        clickElement(experienceGoalCalculatorLink);
    }
    
    public boolean isCalculatorLinkVisible(String calculatorName) {
        Locator link = switch (calculatorName.toLowerCase()) {
            case "retirement" -> retirementCalculatorLink;
            case "social security" -> socialSecurityCalculatorLink;
            case "protected income" -> protectedIncomeCalculatorLink;
            case "long-term care" -> longTermCareCalculatorLink;
            case "emergency fund" -> emergencyFundCalculatorLink;
            case "purchase goal" -> purchaseGoalCalculatorLink;
            case "experience goal" -> experienceGoalCalculatorLink;
            default -> throw new IllegalArgumentException("Unknown calculator: " + calculatorName);
        };
        return isElementVisible(link);
    }
    
    public boolean verifyDisclaimer() {
        Locator disclaimerText = findElementByText("educational");
        return isElementVisible(disclaimerText) || 
               page.content().toLowerCase().contains("educational") ||
               page.content().toLowerCase().contains("disclaimer");
    }
}
