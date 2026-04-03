package com.github.jsonschemafaker.generators;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import com.github.jsonschemafaker.FakerConfig;
import com.github.jsonschemafaker.options.Options;
import com.github.javafaker.Faker;

import java.util.Random;

/**
 * Generator for boolean values based on JSON Schema boolean constraints.
 */
public class BooleanGenerator implements DataGenerator {
    
    private final FakerConfig config;
    private final JsonNode schema;
    private final Options options;
    private final Faker faker;
    private final Random random;
    
    public BooleanGenerator(FakerConfig config, JsonNode schema) {
        this.config = config;
        this.schema = schema;
        this.options = new Options(config);
        this.faker = new Faker(config.getLocale());
        this.random = new Random();
    }
    
    public BooleanGenerator(FakerConfig config, JsonNode schema, Options options, Faker faker) {
        this.config = config;
        this.schema = schema;
        this.options = options;
        this.faker = faker;
        this.random = new Random();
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
            int index = random.nextInt(enumValues.size());
            return enumValues.get(index);
        }
        
        // Check for examples
        if (options.isUseExamples() && schema.has("examples")) {
            JsonNode examples = schema.get("examples");
            int index = random.nextInt(examples.size());
            return examples.get(index);
        }
        
        // Generate random boolean
        return BooleanNode.valueOf(random.nextBoolean());
    }
    
    @Override
    public String getType() {
        return "boolean";
    }
    
    @Override
    public boolean canHandle(JsonNode schema) {
        return schema.has("type") && "boolean".equals(schema.get("type").asText());
    }
} 