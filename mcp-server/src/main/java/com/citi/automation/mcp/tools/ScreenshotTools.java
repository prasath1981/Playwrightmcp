package com.citi.automation.mcp.tools;

import com.citi.automation.core.reporting.AllureManager;
import com.microsoft.playwright.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ScreenshotTools {
    
    private static final Logger logger = LoggerFactory.getLogger(ScreenshotTools.class);
    
    public Map<String, Object> openPageScreenshot(String url) {
        Playwright playwright = null;
        Browser browser = null;
        BrowserContext context = null;
        Page page = null;
        
        try {
            AllureManager.logStep("MCP: Taking screenshot of page: " + url);
            
            playwright = Playwright.create();
            browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            context = browser.newContext(new Browser.NewContextOptions()
                .setUserAgent("QE-Automation")
                .setViewportSize(1920, 1080));
            page = context.newPage();
            
            page.navigate(url);
            page.waitForLoadState();
            
            byte[] screenshot = page.screenshot();
            String screenshotPath = "target/mcp-screenshots/page-" + System.currentTimeMillis() + ".png";
            
            AllureManager.attachScreenshot("MCP Page Screenshot: " + url, screenshot);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("url", url);
            result.put("screenshotPath", screenshotPath);
            result.put("pageTitle", page.title());
            result.put("message", "Screenshot captured successfully");
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error taking screenshot of page: " + url, e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("url", url);
            result.put("message", "Failed to capture screenshot: " + e.getMessage());
            return result;
            
        } finally {
            try {
                if (page != null) page.close();
                if (context != null) context.close();
                if (browser != null) browser.close();
                if (playwright != null) playwright.close();
            } catch (Exception e) {
                logger.warn("Error cleaning up browser resources", e);
            }
        }
    }
    
    public Map<String, Object> getAccessibilityViolations(String url) {
        Playwright playwright = null;
        Browser browser = null;
        BrowserContext context = null;
        Page page = null;
        
        try {
            AllureManager.logStep("MCP: Checking accessibility violations for: " + url);
            
            playwright = Playwright.create();
            browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            context = browser.newContext(new Browser.NewContextOptions()
                .setUserAgent("QE-Automation")
                .setViewportSize(1920, 1080));
            page = context.newPage();
            
            page.navigate(url);
            page.waitForLoadState();
            
            Object axeResults = page.evaluate("""
                if (typeof axe === 'undefined') {
                    return { error: 'axe-core not available on this page' };
                }
                return axe.run();
                """);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("url", url);
            result.put("pageTitle", page.title());
            result.put("axeResults", axeResults);
            result.put("message", "Accessibility check completed");
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error checking accessibility for page: " + url, e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("url", url);
            result.put("message", "Failed to check accessibility: " + e.getMessage());
            return result;
            
        } finally {
            try {
                if (page != null) page.close();
                if (context != null) context.close();
                if (browser != null) browser.close();
                if (playwright != null) playwright.close();
            } catch (Exception e) {
                logger.warn("Error cleaning up browser resources", e);
            }
        }
    }
}
