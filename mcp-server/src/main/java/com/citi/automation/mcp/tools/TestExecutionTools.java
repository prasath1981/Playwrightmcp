package com.citi.automation.mcp.tools;

import com.citi.automation.core.config.ConfigManager;
import com.citi.automation.core.reporting.AllureManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
public class TestExecutionTools {
    
    private static final Logger logger = LoggerFactory.getLogger(TestExecutionTools.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private String lastExecutionResult = "";
    private final String projectRoot = System.getProperty("user.dir");
    
    public Map<String, Object> listTests() {
        try {
            AllureManager.logStep("MCP: Listing available tests");
            
            Map<String, Object> result = new HashMap<>();
            List<String> features = new ArrayList<>();
            
            Path featuresDir = Paths.get(projectRoot, "tests-bdd", "src", "test", "resources", "features");
            if (Files.exists(featuresDir)) {
                Files.walk(featuresDir)
                    .filter(path -> path.toString().endsWith(".feature"))
                    .forEach(path -> {
                        String relativePath = featuresDir.relativize(path).toString();
                        features.add(relativePath);
                    });
            }
            
            result.put("success", true);
            result.put("features", features);
            result.put("totalFeatures", features.size());
            result.put("availableTags", Arrays.asList("@happy", "@smoke", "@retirement", "@social-security", 
                "@protected-income", "@long-term-care", "@emergency-fund", "@purchase-goal", 
                "@experience-goal", "@navigation", "@disclaimer", "@validation"));
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error listing tests", e);
            return createErrorResult("Failed to list tests: " + e.getMessage());
        }
    }
    
    public Map<String, Object> runAll(String tags) {
        try {
            AllureManager.logStep("MCP: Running all tests with tags: " + tags);
            
            List<String> command = new ArrayList<>();
            command.add("mvn");
            command.add("clean");
            command.add("test");
            command.add("-Dtest=TestRunner");
            command.add("-DHEADLESS=true");
            
            if (tags != null && !tags.trim().isEmpty()) {
                command.add("-Dcucumber.filter.tags=" + tags);
            } else {
                command.add("-Dcucumber.filter.tags=@happy");
            }
            
            return executeCommand(command, "Run All Tests");
            
        } catch (Exception e) {
            logger.error("Error running all tests", e);
            return createErrorResult("Failed to run all tests: " + e.getMessage());
        }
    }
    
    public Map<String, Object> runFeature(String featurePath) {
        try {
            AllureManager.logStep("MCP: Running feature: " + featurePath);
            
            List<String> command = new ArrayList<>();
            command.add("mvn");
            command.add("clean");
            command.add("test");
            command.add("-Dtest=TestRunner");
            command.add("-DHEADLESS=true");
            command.add("-Dcucumber.features=" + featurePath);
            
            return executeCommand(command, "Run Feature: " + featurePath);
            
        } catch (Exception e) {
            logger.error("Error running feature: " + featurePath, e);
            return createErrorResult("Failed to run feature: " + e.getMessage());
        }
    }
    
    public Map<String, Object> runScenario(String scenarioName) {
        try {
            AllureManager.logStep("MCP: Running scenario: " + scenarioName);
            
            List<String> command = new ArrayList<>();
            command.add("mvn");
            command.add("clean");
            command.add("test");
            command.add("-Dtest=TestRunner");
            command.add("-DHEADLESS=true");
            command.add("-Dcucumber.filter.name=" + scenarioName);
            
            return executeCommand(command, "Run Scenario: " + scenarioName);
            
        } catch (Exception e) {
            logger.error("Error running scenario: " + scenarioName, e);
            return createErrorResult("Failed to run scenario: " + e.getMessage());
        }
    }
    
    public Map<String, Object> debugLastFailure() {
        try {
            AllureManager.logStep("MCP: Debugging last failure");
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("lastExecutionResult", lastExecutionResult);
            
            Path allureResults = Paths.get(projectRoot, "target", "allure-results");
            if (Files.exists(allureResults)) {
                List<String> failureFiles = new ArrayList<>();
                Files.walk(allureResults)
                    .filter(path -> path.toString().endsWith("-result.json"))
                    .forEach(path -> failureFiles.add(path.getFileName().toString()));
                
                result.put("allureResultFiles", failureFiles);
            }
            
            Path cucumberReports = Paths.get(projectRoot, "target", "cucumber-reports");
            if (Files.exists(cucumberReports)) {
                result.put("cucumberReportPath", cucumberReports.toString());
            }
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error debugging last failure", e);
            return createErrorResult("Failed to debug last failure: " + e.getMessage());
        }
    }
    
    public Map<String, Object> openReport() {
        try {
            AllureManager.logStep("MCP: Opening test report");
            
            Map<String, Object> result = new HashMap<>();
            
            Path allureResults = Paths.get(projectRoot, "target", "allure-results");
            Path cucumberReports = Paths.get(projectRoot, "target", "cucumber-reports");
            
            if (Files.exists(allureResults)) {
                List<String> command = Arrays.asList("allure", "serve", allureResults.toString());
                
                ProcessBuilder pb = new ProcessBuilder(command);
                pb.directory(new File(projectRoot));
                Process process = pb.start();
                
                result.put("success", true);
                result.put("message", "Allure report server started");
                result.put("allureResultsPath", allureResults.toString());
                result.put("reportUrl", "http://localhost:4040");
            } else if (Files.exists(cucumberReports)) {
                result.put("success", true);
                result.put("message", "Cucumber reports available");
                result.put("cucumberReportsPath", cucumberReports.toString());
            } else {
                result.put("success", false);
                result.put("message", "No test reports found. Run tests first.");
            }
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error opening report", e);
            return createErrorResult("Failed to open report: " + e.getMessage());
        }
    }
    
    private Map<String, Object> executeCommand(List<String> command, String operation) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(new File(projectRoot));
            pb.redirectErrorStream(true);
            
            Process process = pb.start();
            
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            
            boolean finished = process.waitFor(300, TimeUnit.SECONDS);
            int exitCode = finished ? process.exitValue() : -1;
            
            if (!finished) {
                process.destroyForcibly();
            }
            
            lastExecutionResult = output.toString();
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", exitCode == 0);
            result.put("exitCode", exitCode);
            result.put("operation", operation);
            result.put("output", output.toString());
            result.put("timestamp", new Date().toString());
            
            if (exitCode == 0) {
                result.put("message", operation + " completed successfully");
            } else {
                result.put("message", operation + " failed with exit code: " + exitCode);
            }
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error executing command: " + command, e);
            return createErrorResult("Failed to execute " + operation + ": " + e.getMessage());
        }
    }
    
    private Map<String, Object> createErrorResult(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", message);
        result.put("timestamp", new Date().toString());
        return result;
    }
}
