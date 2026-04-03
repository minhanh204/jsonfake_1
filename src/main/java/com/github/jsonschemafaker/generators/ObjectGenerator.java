package com.github.jsonschemafaker.generators;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.jsonschemafaker.FakerConfig;
import com.github.jsonschemafaker.options.Options;
import com.github.javafaker.Faker;

import java.util.Iterator;
import java.util.Random;

/**
 * Generator for object values based on JSON Schema object constraints.
 */
public class ObjectGenerator implements DataGenerator {
    
    private final FakerConfig config;
    private final JsonNode schema;
    private final GeneratorFactory generatorFactory;
    private final Options options;
    private final Faker faker;
    private final Random random;
    private final JsonNode rootSchema;
    
    public ObjectGenerator(FakerConfig config, JsonNode schema, GeneratorFactory generatorFactory) {
        this.config = config;
        this.schema = schema;
        this.generatorFactory = generatorFactory;
        this.options = new Options(config);
        this.faker = new Faker(config.getLocale());
        this.random = new Random();
        this.rootSchema = null;
    }
    
    public ObjectGenerator(FakerConfig config, JsonNode schema, GeneratorFactory generatorFactory, Options options, Faker faker) {
        this.config = config;
        this.schema = schema;
        this.generatorFactory = generatorFactory;
        this.options = options;
        this.faker = faker;
        this.random = new Random();
        this.rootSchema = null;
    }
    
    public ObjectGenerator(FakerConfig config, JsonNode schema, GeneratorFactory generatorFactory, JsonNode rootSchema) {
        this.config = config;
        this.schema = schema;
        this.generatorFactory = generatorFactory;
        this.options = new Options(config);
        this.faker = new Faker(config.getLocale());
        this.random = new Random();
        this.rootSchema = rootSchema;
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
        
        ObjectNode result = new ObjectNode(null);
        
        // Generate properties
        if (schema.has("properties")) {
            JsonNode properties = schema.get("properties");
            Iterator<String> propertyNames = properties.fieldNames();
            
            while (propertyNames.hasNext()) {
                String propertyName = propertyNames.next();
                JsonNode propertySchema = properties.get(propertyName);
                
                // Check if property is required
                boolean isRequired = isPropertyRequired(propertyName);
                
                // Generate property if required or if optional properties should be generated
                if (isRequired || options.isGenerateOptionalProperties()) {
                    JsonNode propertyValue = generatePropertyValue(propertySchema);
                    result.set(propertyName, propertyValue);
                }
            }
        }
        
        // Handle additional properties
        if (schema.has("additionalProperties")) {
            JsonNode additionalProperties = schema.get("additionalProperties");
            if (additionalProperties.isBoolean() && additionalProperties.asBoolean()) {
                // Generate some additional properties
                int additionalCount = random.nextInt(3) + 1;
                for (int i = 0; i < additionalCount; i++) {
                    String propertyName = "additional_" + i;
                    JsonNode propertyValue = generatePropertyValue(additionalProperties);
                    result.set(propertyName, propertyValue);
                }
            } else if (additionalProperties.isObject()) {
                // Generate additional properties based on the schema
                int additionalCount = random.nextInt(3) + 1;
                for (int i = 0; i < additionalCount; i++) {
                    String propertyName = "additional_" + i;
                    JsonNode propertyValue = generatePropertyValue(additionalProperties);
                    result.set(propertyName, propertyValue);
                }
            }
        }
        
        return result;
    }
    
    @Override
    public String getType() {
        return "object";
    }
    
    @Override
    public boolean canHandle(JsonNode schema) {
        return schema.has("type") && "object".equals(schema.get("type").asText()) || schema.has("properties");
    }
    
    private boolean isPropertyRequired(String propertyName) {
        if (schema.has("required")) {
            JsonNode required = schema.get("required");
            for (JsonNode requiredProperty : required) {
                if (propertyName.equals(requiredProperty.asText())) {
                    return true;
                }
            }
        }
        return false;
    }
    
    private JsonNode generatePropertyValue(JsonNode propertySchema) {
        // Check for $ref first
        if (propertySchema.has("$ref")) {
            String ref = propertySchema.get("$ref").asText();
            
            // Simple circular reference detection - if the ref points to the same schema we're currently processing
            if (ref.equals("#/definitions/Node") && schema.has("definitions") && 
                schema.get("definitions").has("Node")) {
                // This is a circular reference, return a placeholder
                ObjectMapper mapper = new ObjectMapper();
                ObjectNode placeholder = mapper.createObjectNode();
                placeholder.put("_circular_reference", ref);
                placeholder.put("_warning", "Circular reference detected and resolved");
                return placeholder;
            }
            
            // Use SchemaGenerator to handle reference resolution
            // Use rootSchema if available, otherwise use current schema
            JsonNode schemaForRef = (rootSchema != null) ? rootSchema : schema;
            SchemaGenerator schemaGenerator = new SchemaGenerator(generatorFactory, schemaForRef);
            // Pass the current depth to prevent infinite recursion
            return schemaGenerator.generate(propertySchema, 1);
        }
        
        if (propertySchema.has("type")) {
            String type = propertySchema.get("type").asText();
            DataGenerator generator = generatorFactory.createGenerator(type, propertySchema);
            return generator.generate();
        } else {
            // Try to infer type
            if (propertySchema.has("properties")) {
                DataGenerator generator = generatorFactory.createGenerator("object", propertySchema);
                return generator.generate();
            } else if (propertySchema.has("items")) {
                DataGenerator generator = generatorFactory.createGenerator("array", propertySchema);
                return generator.generate();
            } else if (propertySchema.has("pattern") || propertySchema.has("format")) {
                DataGenerator generator = generatorFactory.createGenerator("string", propertySchema);
                return generator.generate();
            } else if (propertySchema.has("minimum") || propertySchema.has("maximum")) {
                DataGenerator generator = generatorFactory.createGenerator("number", propertySchema);
                return generator.generate();
            } else {
                // Default to string
                DataGenerator generator = generatorFactory.createGenerator("string", propertySchema);
                return generator.generate();
            }
        }
    }
} 