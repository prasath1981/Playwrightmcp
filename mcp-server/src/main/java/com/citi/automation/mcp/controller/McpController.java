package com.citi.automation.mcp.controller;

import com.citi.automation.mcp.tools.ScreenshotTools;
import com.citi.automation.mcp.tools.TestExecutionTools;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/mcp")
public class McpController {
    
    @Autowired
    private TestExecutionTools testExecutionTools;
    
    @Autowired
    private ScreenshotTools screenshotTools;
    
    @GetMapping("/tools/list_tests")
    public Map<String, Object> listTests() {
        return testExecutionTools.listTests();
    }
    
    @PostMapping("/tools/run_all")
    public Map<String, Object> runAll(@RequestParam(required = false) String tags) {
        return testExecutionTools.runAll(tags);
    }
    
    @PostMapping("/tools/run_feature")
    public Map<String, Object> runFeature(@RequestParam String path) {
        return testExecutionTools.runFeature(path);
    }
    
    @PostMapping("/tools/run_scenario")
    public Map<String, Object> runScenario(@RequestParam String name) {
        return testExecutionTools.runScenario(name);
    }
    
    @GetMapping("/tools/debug_last_failure")
    public Map<String, Object> debugLastFailure() {
        return testExecutionTools.debugLastFailure();
    }
    
    @GetMapping("/tools/open_report")
    public Map<String, Object> openReport() {
        return testExecutionTools.openReport();
    }
    
    @PostMapping("/tools/open_page_screenshot")
    public Map<String, Object> openPageScreenshot(@RequestParam String url) {
        return screenshotTools.openPageScreenshot(url);
    }
    
    @PostMapping("/tools/get_accessibility_violations")
    public Map<String, Object> getAccessibilityViolations(@RequestParam String url) {
        return screenshotTools.getAccessibilityViolations(url);
    }
}
