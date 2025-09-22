package com.citi.automation.core.reporting;

import io.qameta.allure.Allure;
import io.qameta.allure.model.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class AllureManager {
    
    private static final Logger logger = LoggerFactory.getLogger(AllureManager.class);
    
    public static void attachText(String name, String content) {
        try {
            Allure.addAttachment(name, "text/plain", 
                new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)), ".txt");
        } catch (Exception e) {
            logger.error("Failed to attach text to Allure report", e);
        }
    }
    
    public static void attachScreenshot(String name, byte[] screenshot) {
        try {
            Allure.addAttachment(name, "image/png", 
                new ByteArrayInputStream(screenshot), ".png");
        } catch (Exception e) {
            logger.error("Failed to attach screenshot to Allure report", e);
        }
    }
    
    public static void attachTrace(String name, byte[] trace) {
        try {
            Allure.addAttachment(name, "application/zip", 
                new ByteArrayInputStream(trace), ".zip");
        } catch (Exception e) {
            logger.error("Failed to attach trace to Allure report", e);
        }
    }
    
    public static void step(String stepName, Runnable step) {
        Allure.step(stepName, () -> {
            step.run();
        });
    }
    
    public static void logStep(String message) {
        logger.info(message);
        Allure.step(message);
    }
    
    public static void logError(String message, Throwable throwable) {
        logger.error(message, throwable);
        Allure.step(message, Status.FAILED);
        if (throwable != null) {
            attachText("Error Details", throwable.getMessage() + "\n" + 
                java.util.Arrays.toString(throwable.getStackTrace()));
        }
    }
}
