package com.github.jsonschemafaker.generators;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.DoubleNode;
import com.fasterxml.jackson.databind.node.IntNode;
import com.github.jsonschemafaker.FakerConfig;
import com.github.jsonschemafaker.options.Options;
import com.github.javafaker.Faker;

import java.util.Random;

/**
 * Generator for number and integer values based on JSON Schema numeric constraints.
 */
public class NumberGenerator implements DataGenerator {
    
    private final FakerConfig config;
    private final JsonNode schema;
    private final Options options;
    private final Faker faker;
    private final Random random;
    
    public NumberGenerator(FakerConfig config, JsonNode schema) {
        this.config = config;
        this.schema = schema;
        this.options = new Options(config);
        this.faker = new Faker(config.getLocale());
        this.random = new Random();
    }
    
    public NumberGenerator(FakerConfig config, JsonNode schema, Options options, Faker faker) {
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
        
        // Generate based on type and constraints
        String type = schema.has("type") ? schema.get("type").asText() : "number";
        
        if ("integer".equals(type)) {
            return generateInteger();
        } else {
            return generateNumber();
        }
    }
    
    @Override
    public String getType() {
        return schema.has("type") ? schema.get("type").asText() : "number";
    }
    
    @Override
    public boolean canHandle(JsonNode schema) {
        if (!schema.has("type")) {
            return false;
        }
        String type = schema.get("type").asText();
        return "number".equals(type) || "integer".equals(type);
    }
    
    private JsonNode generateInteger() {
        long min = Long.MIN_VALUE;
        long max = Long.MAX_VALUE;
        
        if (options.isUseMinimum() && schema.has("minimum")) {
            min = schema.get("minimum").asLong();
        }
        
        if (options.isUseMaximum() && schema.has("maximum")) {
            max = schema.get("maximum").asLong();
        }
        
        if (schema.has("exclusiveMinimum")) {
            min = schema.get("exclusiveMinimum").asLong() + 1;
        }
        
        if (schema.has("exclusiveMaximum")) {
            max = schema.get("exclusiveMaximum").asLong() - 1;
        }
        
        // Handle multipleOf constraint
        long multipleOf = 1;
        if (options.isUseMultipleOf() && schema.has("multipleOf")) {
            multipleOf = schema.get("multipleOf").asLong();
        }
        
        // Generate random integer within range
        long range = max - min + 1;
        long randomValue;
        if (range <= 0) {
            // If min equals max, just return min
            randomValue = min;
        } else {
            randomValue = min + (Math.abs(random.nextLong()) % range);
        }
        
        // Adjust to multipleOf
        if (multipleOf > 1) {
            long remainder = randomValue % multipleOf;
            randomValue = randomValue - remainder;
            // Ensure we're still within bounds
            if (randomValue < min) {
                randomValue = min + ((min - randomValue + multipleOf - 1) / multipleOf) * multipleOf;
            }
            if (randomValue > max) {
                randomValue = max - (max % multipleOf);
            }
        }
        
        return new IntNode((int) randomValue);
    }
    
    private JsonNode generateNumber() {
        double min = Double.MIN_VALUE;
        double max = Double.MAX_VALUE;
        
        if (options.isUseMinimum() && schema.has("minimum")) {
            min = schema.get("minimum").asDouble();
        }
        
        if (options.isUseMaximum() && schema.has("maximum")) {
            max = schema.get("maximum").asDouble();
        }
        
        if (schema.has("exclusiveMinimum")) {
            min = schema.get("exclusiveMinimum").asDouble() + Double.MIN_VALUE;
        }
        
        if (schema.has("exclusiveMaximum")) {
            max = schema.get("exclusiveMaximum").asDouble() - Double.MIN_VALUE;
        }
        
        // Handle multipleOf constraint
        double multipleOf = 1.0;
        if (options.isUseMultipleOf() && schema.has("multipleOf")) {
            multipleOf = schema.get("multipleOf").asDouble();
        }
        
        // Generate random double within range
        double randomValue = min + (random.nextDouble() * (max - min));
        
        // Adjust to multipleOf
        if (multipleOf > 1.0) {
            // For doubles, we need to be more careful with the calculation
            double normalizedValue = randomValue / multipleOf;
            double roundedValue = Math.round(normalizedValue);
            randomValue = roundedValue * multipleOf;
            
            // Ensure we're still within bounds
            if (randomValue < min) {
                randomValue = min + Math.ceil((min - randomValue) / multipleOf) * multipleOf;
            }
            if (randomValue > max) {
                randomValue = max - Math.floor((max - min) / multipleOf) * multipleOf;
            }
        } else if (multipleOf < 1.0 && multipleOf > 0.0) {
            // For fractional multiples, use a different approach
            // Calculate the number of possible multiples in the range
            double startMultiple = Math.ceil(min / multipleOf) * multipleOf;
            double endMultiple = Math.floor(max / multipleOf) * multipleOf;
            
            if (startMultiple <= endMultiple) {
                // Generate a random multiple within the range
                int numMultiples = (int) Math.round((endMultiple - startMultiple) / multipleOf) + 1;
                int randomIndex = random.nextInt(numMultiples);
                randomValue = startMultiple + (randomIndex * multipleOf);
            } else {
                // If no valid multiples in range, use the minimum
                randomValue = min;
            }
        }
        
        return new DoubleNode(randomValue);
    }
} 