package com.citi.automation.core.utils;

import com.citi.automation.core.config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.function.Supplier;

public class WaitUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(WaitUtils.class);
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(
        ConfigManager.getConfig().timeoutSeconds());
    
    public static <T> T waitFor(Supplier<T> condition, Duration timeout) {
        long startTime = System.currentTimeMillis();
        long timeoutMs = timeout.toMillis();
        
        while (System.currentTimeMillis() - startTime < timeoutMs) {
            try {
                T result = condition.get();
                if (result != null && !result.equals(false)) {
                    return result;
                }
            } catch (Exception e) {
                logger.debug("Condition check failed, retrying...", e);
            }
            
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Wait interrupted", e);
            }
        }
        
        throw new RuntimeException("Condition not met within timeout: " + timeout);
    }
    
    public static <T> T waitFor(Supplier<T> condition) {
        return waitFor(condition, DEFAULT_TIMEOUT);
    }
    
    public static void waitForCondition(Supplier<Boolean> condition, Duration timeout) {
        waitFor(condition, timeout);
    }
    
    public static void waitForCondition(Supplier<Boolean> condition) {
        waitFor(condition, DEFAULT_TIMEOUT);
    }
}
