package com.citi.automation.ui.components;

import com.citi.automation.core.utils.WaitUtils;
import com.citi.automation.ui.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.HashMap;
import java.util.Map;

public class ResultCard extends BasePage {
    
    private final Locator cardLocator;
    private final String cardName;
    
    public ResultCard(Page page, Locator cardLocator, String cardName) {
        super(page);
        this.cardLocator = cardLocator;
        this.cardName = cardName;
    }
    
    public boolean isDisplayed() {
        return isElementVisible(cardLocator);
    }
    
    public String getTitle() {
        Locator titleElement = cardLocator.locator("h1, h2, h3, h4, h5, h6").first();
        return titleElement.isVisible() ? titleElement.textContent() : null;
    }
    
    public String getMainResult() {
        Locator resultElement = cardLocator.locator("[data-testid*='result'], .result, .amount, .value").first();
        if (resultElement.isVisible()) {
            return resultElement.textContent();
        }
        
        Locator strongElement = cardLocator.locator("strong, b").first();
        if (strongElement.isVisible()) {
            return strongElement.textContent();
        }
        
        return cardLocator.textContent();
    }
    
    public Map<String, String> getAllResults() {
        Map<String, String> results = new HashMap<>();
        
        cardLocator.locator("*").all().forEach(element -> {
            String text = element.textContent();
            if (text != null && !text.trim().isEmpty()) {
                String tagName = element.evaluate("el => el.tagName").toString().toLowerCase();
                if (tagName.matches("h[1-6]|strong|b|span") && text.matches(".*\\$.*|.*%.*|.*\\d+.*")) {
                    results.put(tagName + "_" + results.size(), text.trim());
                }
            }
        });
        
        return results;
    }
    
    public boolean hasNonEmptyResult() {
        String mainResult = getMainResult();
        return mainResult != null && !mainResult.trim().isEmpty() && 
               !mainResult.toLowerCase().contains("loading") &&
               !mainResult.toLowerCase().contains("calculating");
    }
    
    public boolean containsText(String expectedText) {
        String cardText = cardLocator.textContent();
        return cardText != null && cardText.toLowerCase().contains(expectedText.toLowerCase());
    }
    
    public void waitForResults() {
        waitForElement(cardLocator, com.microsoft.playwright.options.WaitForSelectorState.VISIBLE);
        
        WaitUtils.waitForCondition(() -> {
            String result = getMainResult();
            return result != null && !result.trim().isEmpty() && 
                   !result.toLowerCase().contains("loading") &&
                   !result.toLowerCase().contains("calculating");
        });
    }
}
