package com.github.jsonschemafaker.generators;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.jsonschemafaker.FakerConfig;
import com.github.jsonschemafaker.options.Options;

/**
 * Generator for conditional schemas (if/then/else).
 */
public class ConditionalGenerator implements DataGenerator {
    
    private final FakerConfig config;
    private final JsonNode schema;
    private final GeneratorFactory generatorFactory;
    
    public ConditionalGenerator(FakerConfig config, JsonNode schema, GeneratorFactory generatorFactory) {
        this.config = config;
        this.schema = schema;
        this.generatorFactory = generatorFactory;
    }
    
    @Override
    public JsonNode generate() {
        // For now, delegate to SchemaGenerator for conditional handling
        SchemaGenerator schemaGenerator = new SchemaGenerator(generatorFactory, schema);
        return schemaGenerator.generate(schema);
    }
    
    @Override
    public String getType() {
        return "conditional";
    }
    
    @Override
    public boolean canHandle(JsonNode schema) {
        return schema.has("if");
    }
} 