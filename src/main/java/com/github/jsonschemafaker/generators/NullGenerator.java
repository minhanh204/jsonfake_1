package com.github.jsonschemafaker.generators;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.github.jsonschemafaker.FakerConfig;
import com.github.jsonschemafaker.options.Options;
import com.github.javafaker.Faker;

/**
 * Generator for null values based on JSON Schema null constraints.
 */
public class NullGenerator implements DataGenerator {
    
     final FakerConfig config;
    private final JsonNode schema;
    private final Options options;
     final Faker faker;
    
    public NullGenerator(FakerConfig config, JsonNode schema) {
        this.config = config;
        this.schema = schema;
        this.options = new Options(config);
        this.faker = new Faker(config.getLocale());
    }
    
    public NullGenerator(FakerConfig config, JsonNode schema, Options options, Faker faker) {
        this.config = config;
        this.schema = schema;
        this.options = options;
        this.faker = faker;
    }
    
    @Override
    public JsonNode generate() {
        // Check for default value
        if (options.isUseDefaultValues() && schema.has("default")) {
            return schema.get("default");
        }
        
        // Check for enum
        if (options.isUseEnumValues() && schema.has("enum")) {
            JsonNode enumValues = schema.get("enum");
            // Return the first enum value (assuming null is one of them)
            return enumValues.get(0);
        }
        
        // Check for examples
        if (options.isUseExamples() && schema.has("examples")) {
            JsonNode examples = schema.get("examples");
            // Return the first example (assuming null is one of them)
            return examples.get(0);
        }
        
        // Generate null value
        return NullNode.getInstance();
    }
    
    @Override
    public String getType() {
        return "null";
    }
    
    @Override
    public boolean canHandle(JsonNode schema) {
        return schema.has("type") && "null".equals(schema.get("type").asText());
    }
} 