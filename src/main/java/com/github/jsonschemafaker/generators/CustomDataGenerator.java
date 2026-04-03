package com.github.jsonschemafaker.generators;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Wrapper for custom generator results.
 */
public class CustomDataGenerator implements DataGenerator {
    
    private final JsonNode result;
    
    public CustomDataGenerator(JsonNode result) {
        this.result = result;
    }
    
    @Override
    public JsonNode generate() {
        return result;
    }
    
    @Override
    public String getType() {
        return "custom";
    }
    
    @Override
    public boolean canHandle(JsonNode schema) {
        return true; // Custom generators can handle any schema
    }
} 