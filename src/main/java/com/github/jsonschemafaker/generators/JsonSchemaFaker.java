package com.github.jsonschemafaker.generators;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.jsonschemafaker.FakerConfig;
import com.github.jsonschemafaker.options.Options;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Main class for generating fake data from JSON Schema definitions.
 * This is the Java equivalent of the json-schema-faker npm package.
 * 
 * Features:
 * - Full JSON Schema support (draft-04, draft-06, draft-07, draft-2019-09, draft-2020-12)
 * - Custom generators and formats
 * - Conditional schemas (if/then/else)
 * - Dependencies and property dependencies
 * - Pattern properties and additional properties
 * - Custom faker integration
 * - Comprehensive options and configuration
 */
public class JsonSchemaFaker {
    
    private final ObjectMapper objectMapper;
    private final GeneratorFactory generatorFactory;
    private final SchemaGenerator schemaGenerator;
    private final Options options;
    
    /**
     * Creates a new JsonSchemaFaker instance with default configuration.
     */
    public JsonSchemaFaker() {
        this(new Options());
    }
    
    /**
     * Creates a new JsonSchemaFaker instance with custom options.
     * 
     * @param options The options for the faker
     */
    public JsonSchemaFaker(Options options) {
        this.objectMapper = new ObjectMapper();
        this.options = options;
        this.generatorFactory = new GeneratorFactory(options);
        this.schemaGenerator = new SchemaGenerator(generatorFactory, options);
    }
    
    /**
     * Creates a new JsonSchemaFaker instance with custom configuration.
     * 
     * @param config The configuration for the faker
     */
    public JsonSchemaFaker(FakerConfig config) {
        this.objectMapper = new ObjectMapper();
        this.options = new Options(config);
        this.generatorFactory = new GeneratorFactory(config);
        this.schemaGenerator = new SchemaGenerator(generatorFactory, options);
    }
    
    /**
     * Generates fake data from a JSON Schema string.
     * This is the synchronous version with partial dereferencing.
     * 
     * @param jsonSchema The JSON Schema as a string
     * @return Generated fake data as JsonNode
     * @throws IOException If the schema cannot be parsed
     */
    public JsonNode generate(String jsonSchema) throws IOException {
        if (jsonSchema == null || jsonSchema.trim().isEmpty()) {
            return com.fasterxml.jackson.databind.node.NullNode.getInstance();
        }
        JsonNode schemaNode = objectMapper.readTree(jsonSchema);
        return generate(schemaNode);
    }
    
    /**
     * Generates fake data from a JSON Schema JsonNode.
     * This is the synchronous version with partial dereferencing.
     * 
     * @param schemaNode The JSON Schema as JsonNode
     * @return Generated fake data as JsonNode
     */
    public JsonNode generate(JsonNode schemaNode) {
        // Create a new SchemaGenerator with the root schema for reference resolution
        SchemaGenerator generator = new SchemaGenerator(generatorFactory, schemaNode);
        return generator.generate(schemaNode);
    }
    
    /**
     * Generates fake data from a JSON Schema input stream.
     * 
     * @param inputStream The JSON Schema as input stream
     * @return Generated fake data as JsonNode
     * @throws IOException If the schema cannot be parsed
     */
    public JsonNode generate(InputStream inputStream) throws IOException {
        JsonNode schemaNode = objectMapper.readTree(inputStream);
        return generate(schemaNode);
    }
    
    /**
     * Resolves and generates fake data from a JSON Schema string.
     * This is the synchronous version with full dereferencing.
     * 
     * @param jsonSchema The JSON Schema as a string
     * @return Generated fake data as JsonNode
     * @throws IOException If the schema cannot be parsed
     */
    public JsonNode resolve(String jsonSchema) throws IOException {
        JsonNode schemaNode = objectMapper.readTree(jsonSchema);
        return resolve(schemaNode);
    }
    
    /**
     * Resolves and generates fake data from a JSON Schema JsonNode.
     * This is the synchronous version with full dereferencing.
     * 
     * @param schemaNode The JSON Schema as JsonNode
     * @return Generated fake data as JsonNode
     */
    public JsonNode resolve(JsonNode schemaNode) {
        return schemaGenerator.resolve(schemaNode);
    }
    
    /**
     * Generates fake data and returns it as a Map.
     * 
     * @param jsonSchema The JSON Schema as a string
     * @return Generated fake data as Map
     * @throws IOException If the schema cannot be parsed
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> generateAsMap(String jsonSchema) throws IOException {
        JsonNode result = generate(jsonSchema);
        return objectMapper.convertValue(result, Map.class);
    }
    
    /**
     * Generates fake data and returns it as a specific type.
     * 
     * @param jsonSchema The JSON Schema as a string
     * @param valueType The target type
     * @param <T> The type parameter
     * @return Generated fake data as the specified type
     * @throws IOException If the schema cannot be parsed
     */
    public <T> T generateAs(String jsonSchema, Class<T> valueType) throws IOException {
        JsonNode result = generate(jsonSchema);
        return objectMapper.convertValue(result, valueType);
    }
    
    /**
     * Generates multiple instances of fake data.
     * 
     * @param jsonSchema The JSON Schema as a string
     * @param count The number of instances to generate
     * @return Array of generated fake data
     * @throws IOException If the schema cannot be parsed
     */
    public JsonNode[] generateMultiple(String jsonSchema, int count) throws IOException {
        JsonNode[] results = new JsonNode[count];
        for (int i = 0; i < count; i++) {
            results[i] = generate(jsonSchema);
        }
        return results;
    }
    
    /**
     * Adds a custom generator for a specific format.
     * 
     * @param format The format name
     * @param generator The custom generator function
     */
    public void addFormat(String format, CustomGenerator generator) {
        generatorFactory.addFormat(format, generator);
    }
    
    /**
     * Adds a custom generator for a specific type.
     * 
     * @param type The type name
     * @param generator The custom generator function
     */
    public void addGenerator(String type, CustomGenerator generator) {
        generatorFactory.addGenerator(type, generator);
    }
    
    /**
     * Sets a custom faker instance.
     * 
     * @param faker The custom faker instance
     */
    public void setFaker(com.github.javafaker.Faker faker) {
        generatorFactory.setFaker(faker);
    }
    
    /**
     * Gets the underlying ObjectMapper used for JSON processing.
     * 
     * @return The ObjectMapper instance
     */
    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }
    
    /**
     * Gets the generator factory used for creating data generators.
     * 
     * @return The GeneratorFactory instance
     */
    public GeneratorFactory getGeneratorFactory() {
        return generatorFactory;
    }
    
    /**
     * Gets the options used by this faker.
     * 
     * @return The Options instance
     */
    public Options getOptions() {
        return options;
    }
    
    /**
     * Functional interface for custom generators.
     */
    @FunctionalInterface
    public interface CustomGenerator {
        /**
         * Generates custom data based on the schema.
         * 
         * @param schema The JSON Schema
         * @param options The options
         * @return Generated data as JsonNode
         */
        JsonNode generate(JsonNode schema, Options options);
    }
} 