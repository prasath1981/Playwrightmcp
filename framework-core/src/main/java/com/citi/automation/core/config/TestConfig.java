package com.citi.automation.core.config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.Config.Sources;

@Sources({
    "system:properties",
    "system:env",
    "file:config.properties",
    "classpath:config.properties"
})
public interface TestConfig extends Config {
    
    @Key("BASE_URL")
    @DefaultValue("https://www.citi.com/invest/financial-planning-tools/home")
    String baseUrl();
    
    @Key("HEADLESS")
    @DefaultValue("true")
    boolean headless();
    
    @Key("RETRIES")
    @DefaultValue("2")
    int retries();
    
    @Key("PARALLELISM")
    @DefaultValue("4")
    int parallelism();
    
    @Key("TAGS")
    @DefaultValue("@smoke")
    String tags();
    
    @Key("REPORT_DIR")
    @DefaultValue("target/allure-results")
    String reportDir();
    
    @Key("TIMEOUT_SECONDS")
    @DefaultValue("30")
    int timeoutSeconds();
    
    @Key("CLIENT_TYPE")
    @DefaultValue("ui")
    String clientType();
    
    @Key("USER_AGENT")
    @DefaultValue("QE-Automation")
    String userAgent();
    
    @Key("SHARD_INDEX")
    @DefaultValue("0")
    int shardIndex();
    
    @Key("SHARD_TOTAL")
    @DefaultValue("1")
    int shardTotal();
}
