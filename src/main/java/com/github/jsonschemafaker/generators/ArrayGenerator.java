package com.github.jsonschemafaker.generators;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.jsonschemafaker.FakerConfig;
import com.github.jsonschemafaker.options.Options;
import com.github.javafaker.Faker;
import com.github.jsonschemafaker.generators.SchemaGenerator;

import java.util.Random;
import java.util.Iterator;

/**
 * Generator for array values based on JSON Schema array constraints.
 */
public class ArrayGenerator implements DataGenerator {
    
    private final FakerConfig config;
    private final JsonNode schema;
    private final GeneratorFactory generatorFactory;
    private final Options options;
    private final Faker faker;
    private final Random random;
    
    public ArrayGenerator(FakerConfig config, JsonNode schema, GeneratorFactory generatorFactory) {
        this.config = config;
        this.schema = schema;
        this.generatorFactory = generatorFactory;
        this.options = new Options(config);
        this.faker = new Faker(config.getLocale());
        this.random = new Random();
    }
    
    public ArrayGenerator(FakerConfig config, JsonNode schema, GeneratorFactory generatorFactory, Options options, Faker faker) {
        this.config = config;
        this.schema = schema;
        this.generatorFactory = generatorFactory;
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
        
        ArrayNode result = new ArrayNode(null);
        
        // Determine array length
        int length = determineArrayLength();
        
        // Check if uniqueItems is required
        boolean uniqueItems = false;
        if (schema.has("uniqueItems")) {
            uniqueItems = schema.get("uniqueItems").asBoolean();
        }
        
        // Generate array items
        if (schema.has("items")) {
            JsonNode items = schema.get("items");
            
            if (items.isArray()) {
                // Tuple validation - each item has its own schema
                for (int i = 0; i < Math.min(length, items.size()); i++) {
                    JsonNode itemSchema = items.get(i);
                    JsonNode itemValue = generateItemValue(itemSchema);
                    result.add(itemValue);
                }
                
                // Handle additionalItems for tuple validation
                if (length > items.size() && schema.has("additionalItems")) {
                    JsonNode additionalItems = schema.get("additionalItems");
                    for (int i = items.size(); i < length; i++) {
                        JsonNode itemValue = generateItemValue(additionalItems);
                        result.add(itemValue);
                    }
                }
            } else {
                // Array validation - all items follow the same schema
                if (uniqueItems) {
                    // For unique items, we need to ensure no duplicates
                    java.util.Set<String> generatedValues = new java.util.HashSet<>();
                    
                    // Special handling for enum values to ensure uniqueness
                    if (items.has("enum")) {
                        JsonNode enumValues = items.get("enum");
                        java.util.List<String> availableValues = new java.util.ArrayList<>();
                        
                        // Collect all enum values
                        for (JsonNode enumValue : enumValues) {
                            availableValues.add(enumValue.asText());
                        }
                        
                        // Shuffle the available values
                        java.util.Collections.shuffle(availableValues, random);
                        
                        // Take the first 'length' values
                        for (int i = 0; i < Math.min(length, availableValues.size()); i++) {
                            String value = availableValues.get(i);
                            result.add(new com.fasterxml.jackson.databind.node.TextNode(value));
                        }
                    } else {
                        // For non-enum values, use the original logic
                        for (int i = 0; i < length; i++) {
                            JsonNode itemValue;
                            int attempts = 0;
                            do {
                                itemValue = generateItemValue(items);
                                attempts++;
                                // Prevent infinite loop
                                if (attempts > 100) {
                                    break;
                                }
                            } while (generatedValues.contains(itemValue.asText()));
                            generatedValues.add(itemValue.asText());
                            result.add(itemValue);
                        }
                    }
                } else {
                    // Regular array generation
                    for (int i = 0; i < length; i++) {
                        JsonNode itemValue = generateItemValue(items);
                        result.add(itemValue);
                    }
                }
            }
        } else {
            // No items schema specified, generate random items
            if (uniqueItems) {
                // For unique items, we need to ensure no duplicates
                java.util.Set<String> generatedValues = new java.util.HashSet<>();
                for (int i = 0; i < length; i++) {
                    JsonNode itemValue;
                    int attempts = 0;
                    do {
                        itemValue = generateRandomItem();
                        attempts++;
                        // Prevent infinite loop
                        if (attempts > 100) {
                            break;
                        }
                    } while (generatedValues.contains(itemValue.asText()));
                    generatedValues.add(itemValue.asText());
                    result.add(itemValue);
                }
            } else {
                // Regular array generation
                for (int i = 0; i < length; i++) {
                    JsonNode itemValue = generateRandomItem();
                    result.add(itemValue);
                }
            }
        }
        
        // Handle contains validation
        if (schema.has("contains")) {
            JsonNode containsSchema = schema.get("contains");
            boolean containsSatisfied = false;
            
            // Check if any existing item satisfies the contains schema
            for (JsonNode item : result) {
                if (validateAgainstSchema(item, containsSchema)) {
                    containsSatisfied = true;
                    break;
                }
            }
            
            // If no item satisfies contains, add one that does
            if (!containsSatisfied) {
                // Generate an item that satisfies both the items schema and the contains schema
                JsonNode containsItem;
                if (schema.has("items")) {
                    // Merge the items schema with the contains schema
                    ObjectNode mergedSchema = createMergedSchema(schema.get("items"), containsSchema);
                    containsItem = generateItemValue(mergedSchema);
                } else {
                    // No items schema, just generate from contains schema
                    containsItem = generateItemValue(containsSchema);
                }
                result.add(containsItem);
            }
        }
        
        return result;
    }
    
    @Override
    public String getType() {
        return "array";
    }
    
    @Override
    public boolean canHandle(JsonNode schema) {
        return schema.has("type") && "array".equals(schema.get("type").asText()) || schema.has("items");
    }
    
    private int determineArrayLength() {
        int minLength = options.getMinArrayLength();
        int maxLength = options.getMaxArrayLength();
        
        if (schema.has("minItems")) {
            minLength = Math.max(minLength, schema.get("minItems").asInt());
        }
        
        if (schema.has("maxItems")) {
            maxLength = Math.min(maxLength, schema.get("maxItems").asInt());
        }
        
        // Handle uniqueItems constraint
        boolean uniqueItems = false;
        if (options.isUniqueItems() && schema.has("uniqueItems")) {
            uniqueItems = schema.get("uniqueItems").asBoolean();
        }
        
        // If uniqueItems is true, ensure we don't exceed the maximum possible unique items
        if (uniqueItems && schema.has("items")) {
            JsonNode items = schema.get("items");
            if (items.has("enum")) {
                int uniqueOptions = items.get("enum").size();
                maxLength = Math.min(maxLength, uniqueOptions);
                // Also ensure minLength doesn't exceed the number of unique options
                minLength = Math.min(minLength, uniqueOptions);
            }
        }
        
        // Ensure minLength doesn't exceed maxLength
        if (minLength > maxLength) {
            minLength = maxLength;
        }
        
        // Handle case where both are 0
        if (minLength == 0 && maxLength == 0) {
            return 0;
        }
        
        // Ensure we have at least 1 item if minLength is 0 but we have constraints
        if (minLength == 0 && (schema.has("contains") || uniqueItems)) {
            minLength = 1;
        }
        
        return random.nextInt(maxLength - minLength + 1) + minLength;
    }
    
    private JsonNode generateItemValue(JsonNode itemSchema) {
        // Check for $ref first
        if (itemSchema.has("$ref")) {
            String ref = itemSchema.get("$ref").asText();
            // Resolve the reference using SchemaGenerator
            SchemaGenerator schemaGenerator = new SchemaGenerator(generatorFactory, schema);
            return schemaGenerator.generate(itemSchema);
        }
        
        // Check for composition schemas first
        if (itemSchema.has("allOf") || itemSchema.has("anyOf") || itemSchema.has("oneOf") || itemSchema.has("if")) {
            // Use SchemaGenerator to handle complex schemas
            SchemaGenerator schemaGenerator = new SchemaGenerator(generatorFactory, schema);
            return schemaGenerator.generate(itemSchema);
        }
        
        if (itemSchema.has("type")) {
            String type = itemSchema.get("type").asText();
            DataGenerator generator = generatorFactory.createGenerator(type, itemSchema);
            return generator.generate();
        } else {
            // Try to infer type
            if (itemSchema.has("properties")) {
                DataGenerator generator = generatorFactory.createGenerator("object", itemSchema);
                return generator.generate();
            } else if (itemSchema.has("items")) {
                DataGenerator generator = generatorFactory.createGenerator("array", itemSchema);
                return generator.generate();
            } else if (itemSchema.has("pattern") || itemSchema.has("format")) {
                DataGenerator generator = generatorFactory.createGenerator("string", itemSchema);
                return generator.generate();
            } else if (itemSchema.has("minimum") || itemSchema.has("maximum")) {
                DataGenerator generator = generatorFactory.createGenerator("number", itemSchema);
                return generator.generate();
            } else {
                // Default to string
                DataGenerator generator = generatorFactory.createGenerator("string", itemSchema);
                return generator.generate();
            }
        }
    }
    
    private JsonNode generateRandomItem() {
        // Generate a random item when no schema is specified
        // Avoid infinite recursion by limiting array nesting
        int typeChoice = random.nextInt(3); // Only 3 types to avoid array recursion
        switch (typeChoice) {
            case 0:
                ObjectNode stringSchema = new ObjectNode(com.fasterxml.jackson.databind.node.JsonNodeFactory.instance);
                stringSchema.put("type", "string");
                DataGenerator stringGenerator = generatorFactory.createGenerator("string", stringSchema);
                return stringGenerator.generate();
            case 1:
                ObjectNode numberSchema = new ObjectNode(com.fasterxml.jackson.databind.node.JsonNodeFactory.instance);
                numberSchema.put("type", "number");
                DataGenerator numberGenerator = generatorFactory.createGenerator("number", numberSchema);
                return numberGenerator.generate();
            case 2:
                ObjectNode booleanSchema = new ObjectNode(com.fasterxml.jackson.databind.node.JsonNodeFactory.instance);
                booleanSchema.put("type", "boolean");
                DataGenerator booleanGenerator = generatorFactory.createGenerator("boolean", booleanSchema);
                return booleanGenerator.generate();
            default:
                ObjectNode defaultSchema = new ObjectNode(com.fasterxml.jackson.databind.node.JsonNodeFactory.instance);
                defaultSchema.put("type", "string");
                DataGenerator defaultGenerator = generatorFactory.createGenerator("string", defaultSchema);
                return defaultGenerator.generate();
        }
    }
    
    private boolean validateAgainstSchema(JsonNode value, JsonNode schema) {
        // This is a simplified validation - in a real implementation,
        // you'd want a proper JSON Schema validator
        
        // Check type
        if (schema.has("type")) {
            String expectedType = schema.get("type").asText();
            String actualType = getJsonType(value);
            
            if (!expectedType.equals(actualType)) {
                return false;
            }
        }
        
        // Check enum
        if (schema.has("enum")) {
            JsonNode enumValues = schema.get("enum");
            boolean found = false;
            for (JsonNode enumValue : enumValues) {
                if (value.equals(enumValue)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        
        // Check const
        if (schema.has("const")) {
            return value.equals(schema.get("const"));
        }
        
        // Check properties
        if (schema.has("properties") && value.isObject()) {
            JsonNode properties = schema.get("properties");
            Iterator<String> propertyNames = properties.fieldNames();
            while (propertyNames.hasNext()) {
                String propertyName = propertyNames.next();
                JsonNode propertySchema = properties.get(propertyName);
                
                if (!value.has(propertyName)) {
                    // For contains validation, if a property is specified in the schema,
                    // the item must have that property (even if not explicitly required)
                    return false;
                }
                
                // Recursively validate the property value
                if (!validateAgainstSchema(value.get(propertyName), propertySchema)) {
                    return false;
                }
            }
        }
        
        // For now, assume validation passes if basic checks pass
        return true;
    }
    
    private String getJsonType(JsonNode value) {
        if (value.isTextual()) return "string";
        if (value.isNumber()) {
            if (value.isInt()) return "integer";
            return "number";
        }
        if (value.isBoolean()) return "boolean";
        if (value.isNull()) return "null";
        if (value.isObject()) return "object";
        if (value.isArray()) return "array";
        return "string"; // default
    }
    
    private ObjectNode createMergedSchema(JsonNode itemsSchema, JsonNode containsSchema) {
        ObjectNode merged = new ObjectNode(com.fasterxml.jackson.databind.node.JsonNodeFactory.instance);
        
        // Use allOf to combine both schemas
        ArrayNode allOf = merged.putArray("allOf");
        allOf.add(itemsSchema);
        allOf.add(containsSchema);
        
        return merged;
    }
} 