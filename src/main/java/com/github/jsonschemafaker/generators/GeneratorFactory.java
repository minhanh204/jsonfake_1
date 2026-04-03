package com.github.jsonschemafaker.generators;

import com.github.jsonschemafaker.FakerConfig;
import com.github.jsonschemafaker.options.Options;
import com.fasterxml.jackson.databind.JsonNode;
import com.github.javafaker.Faker;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Factory class for creating data generators based on JSON Schema types.
 */
public class GeneratorFactory {
    
    private final FakerConfig config;
    private final Options options;
    private final Map<String, JsonSchemaFaker.CustomGenerator> customGenerators;
    private final Map<String, JsonSchemaFaker.CustomGenerator> customFormats;
    private Faker faker;
    private JsonNode rootSchema;
    
    /**
     * Creates a new GeneratorFactory with default configuration.
     */
    public GeneratorFactory() {
        this(new FakerConfig());
    }
    
    /**
     * Creates a new GeneratorFactory with custom configuration.
     * 
     * @param config The configuration for the generators
     */
    public GeneratorFactory(FakerConfig config) {
        this.config = config;
        this.options = new Options(config);
        this.customGenerators = new ConcurrentHashMap<>();
        this.customFormats = new ConcurrentHashMap<>();
        this.faker = new Faker(config.getLocale());
    }
    
    /**
     * Creates a new GeneratorFactory with custom options.
     * 
     * @param options The options for the generators
     */
    public GeneratorFactory(Options options) {
        this.config = new FakerConfig();
        this.options = options;
        this.customGenerators = new ConcurrentHashMap<>();
        this.customFormats = new ConcurrentHashMap<>();
        this.faker = new Faker(options.getLocale());
    }
    
    /**
     * Creates a generator for the specified JSON Schema type.
     * 
     * @param type The JSON Schema type (string, number, integer, boolean, object, array)
     * @param schema The complete schema node
     * @return A generator instance for the specified type
     */
    public DataGenerator createGenerator(String type, JsonNode schema) {
        // Check for custom generators first
        if (options.isUseCustomGenerators() && customGenerators.containsKey(type)) {
            JsonNode result = customGenerators.get(type).generate(schema, options);
            return new CustomDataGenerator(result);
        }
        
        switch (type.toLowerCase()) {
            case "string":
                return new StringGenerator(config, schema, options, faker, this);
            case "number":
            case "integer":
                return new NumberGenerator(config, schema, options, faker);
            case "boolean":
                return new BooleanGenerator(config, schema, options, faker);
            case "object":
                return new ObjectGenerator(config, schema, this, options, faker);
            case "array":
                return new ArrayGenerator(config, schema, this, options, faker);
            case "null":
                return new NullGenerator(config, schema, options, faker);
            default:
                throw new IllegalArgumentException("Unsupported JSON Schema type: " + type);
        }
    }
    
    /**
     * Creates a generator for the given schema.
     * 
     * @param schema The JSON Schema to generate data for
     * @return A data generator that can handle the schema
     */
    public DataGenerator createGenerator(JsonNode schema) {
        // Check for conditional schemas first
        if (schema.has("if")) {
            return new ConditionalGenerator(config, schema, this);
        }
        
        // Check for composition operators
        if (schema.has("allOf") || schema.has("anyOf") || 
            schema.has("oneOf") || schema.has("not")) {
            return new CompositionGenerator(config, schema, this);
        }
        
        // Check for type-specific generators
        if (schema.has("type")) {
            String type = schema.get("type").asText();
            return createGenerator(type, schema);
        }
        
        // Check for other schema properties to infer type
        if (schema.has("properties")) {
            return new ObjectGenerator(config, schema, this, rootSchema);
        } else if (schema.has("items")) {
            return new ArrayGenerator(config, schema, this, options, faker);
        } else if (schema.has("pattern") || schema.has("format")) {
            return new StringGenerator(config, schema, options, faker, this);
        } else if (schema.has("minimum") || schema.has("maximum")) {
            return new NumberGenerator(config, schema, options, faker);
        } else if (schema.has("enum")) {
            // For enum without type, we'll use string generator
            return new StringGenerator(config, schema, options, faker, this);
        }
        
        // Default to string generator
        return new StringGenerator(config, schema, options, faker, this);
    }
    
    /**
     * Gets the configuration used by this factory.
     * 
     * @return The FakerConfig instance
     */
    public FakerConfig getConfig() {
        return config;
    }
    
    /**
     * Gets the options used by this factory.
     * 
     * @return The Options instance
     */
    public Options getOptions() {
        return options;
    }
    
    /**
     * Gets the faker instance used by this factory.
     * 
     * @return The Faker instance
     */
    public Faker getFaker() {
        return faker;
    }
    
    /**
     * Sets a custom faker instance.
     * 
     * @param faker The custom faker instance
     */
    public void setFaker(Faker faker) {
        this.faker = faker;
    }
    
    /**
     * Adds a custom generator for a specific type.
     * 
     * @param type The type name
     * @param generator The custom generator function
     */
    public void addGenerator(String type, JsonSchemaFaker.CustomGenerator generator) {
        customGenerators.put(type, generator);
    }
    
    /**
     * Adds a custom generator for a specific format.
     * 
     * @param format The format name
     * @param generator The custom generator function
     */
    public void addFormat(String format, JsonSchemaFaker.CustomGenerator generator) {
        customFormats.put(format, generator);
    }
    
    /**
     * Gets a custom format generator.
     * 
     * @param format The format name
     * @return The custom generator or null if not found
     */
    public JsonSchemaFaker.CustomGenerator getCustomFormat(String format) {
        return customFormats.get(format);
    }
    
    /**
     * Sets the root schema for reference resolution.
     * 
     * @param rootSchema The root schema containing definitions
     */
    public void setRootSchema(JsonNode rootSchema) {
        this.rootSchema = rootSchema;
    }
} 