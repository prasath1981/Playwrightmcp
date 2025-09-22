package com.citi.automation.ui.pages;

import com.citi.automation.core.config.ConfigManager;
import com.citi.automation.core.reporting.AllureManager;
import com.citi.automation.core.utils.WaitUtils;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class BasePage {
    
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final Page page;
    protected final Duration defaultTimeout = Duration.ofSeconds(
        ConfigManager.getConfig().timeoutSeconds());
    
    public BasePage(Page page) {
        this.page = page;
    }
    
    protected void navigateTo(String url) {
        AllureManager.logStep("Navigating to: " + url);
        page.navigate(url);
        waitForPageLoad();
    }
    
    protected void waitForPageLoad() {
        page.waitForLoadState();
        AllureManager.logStep("Page loaded successfully");
    }
    
    protected Locator findElement(String selector) {
        return page.locator(selector);
    }
    
    protected Locator findElementByText(String text) {
        return page.getByText(text);
    }
    
    protected Locator findElementByRole(String role, String name) {
        return page.getByRole(com.microsoft.playwright.options.AriaRole.valueOf(role.toUpperCase()), 
            new Page.GetByRoleOptions().setName(name));
    }
    
    protected Locator findElementByLabel(String label) {
        return page.getByLabel(label);
    }
    
    protected void clickElement(Locator element) {
        waitForElement(element, WaitForSelectorState.VISIBLE);
        AllureManager.logStep("Clicking element: " + element);
        element.click();
    }
    
    protected void fillInput(Locator element, String value) {
        waitForElement(element, WaitForSelectorState.VISIBLE);
        AllureManager.logStep("Filling input with value: " + value);
        element.clear();
        element.fill(value);
    }
    
    protected void selectOption(Locator element, String value) {
        waitForElement(element, WaitForSelectorState.VISIBLE);
        AllureManager.logStep("Selecting option: " + value);
        element.selectOption(value);
    }
    
    protected String getText(Locator element) {
        waitForElement(element, WaitForSelectorState.VISIBLE);
        return element.textContent();
    }
    
    protected boolean isElementVisible(Locator element) {
        try {
            return element.isVisible();
        } catch (Exception e) {
            return false;
        }
    }
    
    protected void waitForElement(Locator element, WaitForSelectorState state) {
        element.waitFor(new Locator.WaitForOptions()
            .setState(state)
            .setTimeout(defaultTimeout.toMillis()));
    }
    
    protected void waitForElementToDisappear(Locator element) {
        element.waitFor(new Locator.WaitForOptions()
            .setState(WaitForSelectorState.HIDDEN)
            .setTimeout(defaultTimeout.toMillis()));
    }
    
    protected void scrollToElement(Locator element) {
        element.scrollIntoViewIfNeeded();
    }
    
    protected byte[] takeScreenshot() {
        return page.screenshot();
    }
    
    protected void attachScreenshot(String name) {
        AllureManager.attachScreenshot(name, takeScreenshot());
    }
    
    protected String getCurrentUrl() {
        return page.url();
    }
    
    protected String getPageTitle() {
        return page.title();
    }
    
    protected void waitForUrl(String urlPattern) {
        page.waitForURL(urlPattern, new Page.WaitForURLOptions()
            .setTimeout(defaultTimeout.toMillis()));
    }
}
