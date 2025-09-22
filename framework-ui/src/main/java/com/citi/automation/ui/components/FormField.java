package com.citi.automation.ui.components;

import com.citi.automation.ui.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class FormField extends BasePage {
    
    private final Locator fieldLocator;
    private final String fieldName;
    
    public FormField(Page page, Locator fieldLocator, String fieldName) {
        super(page);
        this.fieldLocator = fieldLocator;
        this.fieldName = fieldName;
    }
    
    public void enterValue(String value) {
        logger.info("Entering value '{}' in field '{}'", value, fieldName);
        fillInput(fieldLocator, value);
    }
    
    public void enterValue(double value) {
        enterValue(String.valueOf(value));
    }
    
    public void enterValue(int value) {
        enterValue(String.valueOf(value));
    }
    
    public String getValue() {
        return fieldLocator.inputValue();
    }
    
    public boolean isRequired() {
        return fieldLocator.getAttribute("required") != null;
    }
    
    public boolean hasError() {
        return fieldLocator.getAttribute("aria-invalid") != null && 
               fieldLocator.getAttribute("aria-invalid").equals("true");
    }
    
    public String getErrorMessage() {
        String ariaDescribedBy = fieldLocator.getAttribute("aria-describedby");
        if (ariaDescribedBy != null) {
            Locator errorElement = page.locator("#" + ariaDescribedBy);
            if (errorElement.isVisible()) {
                return errorElement.textContent();
            }
        }
        return null;
    }
    
    public void clear() {
        fieldLocator.clear();
    }
    
    public boolean isVisible() {
        return isElementVisible(fieldLocator);
    }
    
    public boolean isEnabled() {
        return fieldLocator.isEnabled();
    }
}
