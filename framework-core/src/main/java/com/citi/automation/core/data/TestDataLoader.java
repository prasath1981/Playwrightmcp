package com.citi.automation.core.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class TestDataLoader {
    
    private static final Logger logger = LoggerFactory.getLogger(TestDataLoader.class);
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());
    
    public static <T> T loadTestData(String fileName, Class<T> clazz) {
        try (InputStream inputStream = TestDataLoader.class.getClassLoader()
                .getResourceAsStream("testdata/" + fileName)) {
            
            if (inputStream == null) {
                throw new IllegalArgumentException("Test data file not found: " + fileName);
            }
            
            return objectMapper.readValue(inputStream, clazz);
        } catch (IOException e) {
            logger.error("Failed to load test data from file: {}", fileName, e);
            throw new RuntimeException("Failed to load test data", e);
        }
    }
    
    @SuppressWarnings("unchecked")
    public static Map<String, Object> loadTestDataAsMap(String fileName) {
        return loadTestData(fileName, Map.class);
    }
}
