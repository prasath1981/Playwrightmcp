package com.citi.automation.core.config;

import org.aeonbits.owner.ConfigFactory;

public class ConfigManager {
    
    private static TestConfig config;
    
    static {
        config = ConfigFactory.create(TestConfig.class);
    }
    
    public static TestConfig getConfig() {
        return config;
    }
    
    public static void setProperty(String key, String value) {
        System.setProperty(key, value);
        config = ConfigFactory.create(TestConfig.class);
    }
}
