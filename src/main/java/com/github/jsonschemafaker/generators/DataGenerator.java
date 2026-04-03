package com.github.jsonschemafaker.generators;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Interface for all data generators.
 * Each generator is responsible for creating fake data for a specific JSON Schema type.
 */
public interface DataGenerator {
    
    /**
     * Generates fake data based on the schema definition.
     * 
     * @return Generated data as JsonNode
     */
    JsonNode generate();
    
    /**
     * Gets the type of data this generator produces.
     * 
     * @return The JSON Schema type (string, number, integer, boolean, object, array, null)
     */
    String getType();
    
    /**
     * Checks if this generator can handle the given schema.
     * 
     * @param schema The JSON Schema to check
     * @return true if this generator can handle the schema, false otherwise
     */
    boolean canHandle(com.fasterxml.jackson.databind.JsonNode schema);
} 