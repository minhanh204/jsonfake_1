package com.github.jsonschemafaker.generators;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.jsonschemafaker.options.Options;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;

/**
 * Main schema generator that analyzes JSON Schema and delegates to appropriate generators.
 */
public class SchemaGenerator {
    
    private final GeneratorFactory generatorFactory;
    private final Options options;
    private final Map<String, JsonNode> definitions;
    private final JsonNode rootSchema;
    private static final int MAX_RECURSION_DEPTH = 10;
    private final Set<String> resolvingRefs;
    
    /**
     * Creates a new SchemaGenerator with the specified generator factory.
     * 
     * @param generatorFactory The factory for creating data generators
     */
    public SchemaGenerator(GeneratorFactory generatorFactory) {
        this.generatorFactory = generatorFactory;
        this.options = generatorFactory.getOptions();
        this.definitions = new ConcurrentHashMap<>();
        this.rootSchema = null;
        this.resolvingRefs = Collections.newSetFromMap(new ConcurrentHashMap<>());
    }
    
    /**
     * Creates a new SchemaGenerator with the specified generator factory and root schema.
     * 
     * @param generatorFactory The factory for creating data generators
     * @param rootSchema The root schema containing definitions
     */
    public SchemaGenerator(GeneratorFactory generatorFactory, JsonNode rootSchema) {
        this.generatorFactory = generatorFactory;
        this.options = generatorFactory.getOptions();
        this.rootSchema = rootSchema;
        this.definitions = new ConcurrentHashMap<>();
        this.resolvingRefs = Collections.newSetFromMap(new ConcurrentHashMap<>());
        if (rootSchema != null && rootSchema.has("definitions")) {
            loadDefinitions(rootSchema.get("definitions"));
        }
        // Set the root schema on the generator factory for reference resolution
        generatorFactory.setRootSchema(rootSchema);
    }
    
    /**
     * Creates a new SchemaGenerator with the specified generator factory and options.
     * 
     * @param generatorFactory The factory for creating data generators
     * @param options The options for the generator
     */
    public SchemaGenerator(GeneratorFactory generatorFactory, Options options) {
        this.generatorFactory = generatorFactory;
        this.options = options;
        this.definitions = new ConcurrentHashMap<>();
        this.rootSchema = null;
        this.resolvingRefs = Collections.newSetFromMap(new ConcurrentHashMap<>());
    }
    
    /**
     * Generates fake data from a JSON Schema.
     * 
     * @param schema The JSON Schema as JsonNode
     * @return Generated fake data as JsonNode
     */
    public JsonNode generate(JsonNode schema) {
        return generate(schema, 0);
    }
    
    public JsonNode generate(JsonNode schema, int depth) {
        if (depth > MAX_RECURSION_DEPTH) {
            return new ObjectMapper().createObjectNode().put("error", "max_recursion_depth_exceeded");
        }
        
        if (schema == null || schema.isNull()) {
            return NullNode.getInstance();
        }
        
        // Load definitions if this is the root schema (depth == 0)
        if (depth == 0 && options.isUseDefinitions() && schema.has("definitions")) {
            loadDefinitions(schema.get("definitions"));
        }
        
        // Check for $ref (reference)
        if (options.isResolveReferences() && schema.has("$ref")) {
            JsonNode resolvedSchema = resolveReference(schema.get("$ref").asText(), schema);
            return generate(resolvedSchema, depth + 1);
        }
        
        // Check for oneOf, anyOf, allOf
        if (options.isUseOneOf() && schema.has("oneOf")) {
            return handleOneOf(schema, depth);
        }
        
        if (options.isUseAnyOf() && schema.has("anyOf")) {
            return handleAnyOf(schema, depth);
        }
        
        if (options.isUseAllOf() && schema.has("allOf")) {
            return handleAllOf(schema, depth);
        }
        
        // Check for if/then/else
        if (options.isUseIfThenElse() && schema.has("if")) {
            return handleIfThenElse(schema, depth);
        }
        
        // Check for enum
        if (options.isUseEnumValues() && schema.has("enum")) {
            return handleEnum(schema);
        }
        
        // Check for const
        if (schema.has("const")) {
            return schema.get("const");
        }
        
        // Check for type
        if (schema.has("type")) {
            String type = schema.get("type").asText();
            DataGenerator generator = generatorFactory.createGenerator(type, schema);
            return generator.generate();
        }
        
        // If no type is specified, try to infer from other properties
        return inferTypeAndGenerate(schema);
    }
    
    /**
     * Handles oneOf schemas by randomly selecting one of the options.
     */
    private JsonNode handleOneOf(JsonNode schema, int depth) {
        JsonNode oneOf = schema.get("oneOf");
        int index = (int) (Math.random() * oneOf.size());
        JsonNode selectedSchema = oneOf.get(index);
        
        // Create a clean schema without problematic keywords
        ObjectNode cleanSchema = new ObjectMapper().createObjectNode();
        
        // Copy all properties except problematic ones
        Iterator<String> fieldNames = schema.fieldNames();
        while (fieldNames.hasNext()) {
            String fieldName = fieldNames.next();
            if (!"oneOf".equals(fieldName) && !"anyOf".equals(fieldName) && !"allOf".equals(fieldName)) {
                cleanSchema.set(fieldName, schema.get(fieldName));
            }
        }
        
        // Merge with selected schema
        JsonNode mergedSchema = mergeSchemas(cleanSchema, selectedSchema);
        return generate(mergedSchema, depth + 1);
    }
    
    /**
     * Handles anyOf schemas by randomly selecting one of the options.
     */
    private JsonNode handleAnyOf(JsonNode schema, int depth) {
        JsonNode anyOf = schema.get("anyOf");
        int index = (int) (Math.random() * anyOf.size());
        JsonNode selectedSchema = anyOf.get(index);
        
        // Create a clean schema without problematic keywords
        ObjectNode cleanSchema = new ObjectMapper().createObjectNode();
        
        // Copy all properties except problematic ones
        Iterator<String> fieldNames = schema.fieldNames();
        while (fieldNames.hasNext()) {
            String fieldName = fieldNames.next();
            if (!"oneOf".equals(fieldName) && !"anyOf".equals(fieldName) && !"allOf".equals(fieldName)) {
                cleanSchema.set(fieldName, schema.get(fieldName));
            }
        }
        
        // Merge with selected schema
        JsonNode mergedSchema = mergeSchemas(cleanSchema, selectedSchema);
        return generate(mergedSchema, depth + 1);
    }
    
    /**
     * Handles allOf schemas by merging all schemas and generating.
     */
    private JsonNode handleAllOf(JsonNode schema, int depth) {
        JsonNode allOf = schema.get("allOf");
        
        // Check if any sub-schema has enum constraints
        JsonNode enumSchema = null;
        for (JsonNode subSchema : allOf) {
            if (subSchema.has("enum")) {
                enumSchema = subSchema;
                break;
            }
        }
        
        // If we have enum constraints, prioritize them
        if (enumSchema != null) {
            return generate(enumSchema, depth + 1);
        }
        
        // Start with the first sub-schema as the base
        JsonNode baseResult = generate(allOf.get(0), depth + 1);
        
        // Apply each remaining sub-schema in allOf
        for (int i = 1; i < allOf.size(); i++) {
            JsonNode subSchema = allOf.get(i);
            // Check if this sub-schema has conditional logic
            if (subSchema.has("if")) {
                // For conditional schemas in allOf, we need to evaluate the condition against the base result
                // and potentially merge additional properties
                JsonNode ifSchema = subSchema.get("if");
                JsonNode thenSchema = subSchema.has("then") ? subSchema.get("then") : null;
                JsonNode elseSchema = subSchema.has("else") ? subSchema.get("else") : null;
                
                // Check if the base result satisfies the if condition
                boolean conditionSatisfied = checkIfCondition(baseResult, ifSchema);
                
                // Apply then or else schema by merging properties
                if (conditionSatisfied && thenSchema != null) {
                    JsonNode thenResult = generate(thenSchema, depth + 1);
                    baseResult = mergeResults(baseResult, thenResult);
                } else if (!conditionSatisfied && elseSchema != null) {
                    JsonNode elseResult = generate(elseSchema, depth + 1);
                    baseResult = mergeResults(baseResult, elseResult);
                }
            } else {
                // Generate from the sub-schema and merge
                JsonNode subResult = generate(subSchema, depth + 1);
                baseResult = mergeResults(baseResult, subResult);
            }
        }
        
        return baseResult;
    }
    
    /**
     * Handles if/then/else schemas.
     */
    private JsonNode handleIfThenElse(JsonNode schema, int depth) {
        JsonNode ifSchema = schema.get("if");
        JsonNode thenSchema = schema.has("then") ? schema.get("then") : null;
        JsonNode elseSchema = schema.has("else") ? schema.get("else") : null;
        
        // For conditional schemas without a base type, we need to generate a test value
        // to determine which branch to take
        if (!schema.has("type") && !schema.has("properties")) {
            // Generate a test value based on the if schema
            JsonNode testValue = generate(ifSchema, depth + 1);
            boolean conditionSatisfied = checkIfCondition(testValue, ifSchema);
            
            if (conditionSatisfied && thenSchema != null) {
                return generate(thenSchema, depth + 1);
            } else if (!conditionSatisfied && elseSchema != null) {
                return generate(elseSchema, depth + 1);
            } else {
                return testValue;
            }
        }
        
        // For schemas with a base type, merge with conditional logic
        ObjectNode baseSchema = new ObjectMapper().createObjectNode();
        Iterator<String> fieldNames = schema.fieldNames();
        while (fieldNames.hasNext()) {
            String fieldName = fieldNames.next();
            if (!"if".equals(fieldName) && !"then".equals(fieldName) && !"else".equals(fieldName)) {
                baseSchema.set(fieldName, schema.get(fieldName));
            }
        }
        
        // Generate the base object
        JsonNode baseResult = generate(baseSchema, depth + 1);
        
        // Check if the if condition is satisfied
        boolean conditionSatisfied = checkIfCondition(baseResult, ifSchema);
        
        // Apply then or else schema
        if (conditionSatisfied && thenSchema != null) {
            JsonNode thenResult = generate(thenSchema, depth + 1);
            return mergeResults(baseResult, thenResult);
        } else if (!conditionSatisfied && elseSchema != null) {
            JsonNode elseResult = generate(elseSchema, depth + 1);
            return mergeResults(baseResult, elseResult);
        }
        
        return baseResult;
    }
    
    /**
     * Checks if a generated result satisfies the if condition.
     */
    private boolean checkIfCondition(JsonNode result, JsonNode ifSchema) {
        // Check type constraint
        if (ifSchema.has("type")) {
            String expectedType = ifSchema.get("type").asText();
            String actualType = getJsonType(result);
            
            if (!expectedType.equals(actualType)) {
                return false;
            }
        }
        
        // Check properties constraint
        if (ifSchema.has("properties")) {
            JsonNode properties = ifSchema.get("properties");
            Iterator<String> propertyNames = properties.fieldNames();
            while (propertyNames.hasNext()) {
                String propertyName = propertyNames.next();
                JsonNode propertySchema = properties.get(propertyName);
                
                if (!result.has(propertyName)) {
                    return false;
                }
                
                // Check const constraint
                if (propertySchema.has("const")) {
                    if (!result.get(propertyName).equals(propertySchema.get("const"))) {
                        return false;
                    }
                }
                
                // Check type constraint for property
                if (propertySchema.has("type")) {
                    String expectedPropertyType = propertySchema.get("type").asText();
                    String actualPropertyType = getJsonType(result.get(propertyName));
                    
                    if (!expectedPropertyType.equals(actualPropertyType)) {
                        return false;
                    }
                }
                
                // Check minLength constraint for string properties
                if (propertySchema.has("minLength") && result.get(propertyName).isTextual()) {
                    int minLength = propertySchema.get("minLength").asInt();
                    if (result.get(propertyName).asText().length() < minLength) {
                        return false;
                    }
                }
                
                // Check maxLength constraint for string properties
                if (propertySchema.has("maxLength") && result.get(propertyName).isTextual()) {
                    int maxLength = propertySchema.get("maxLength").asInt();
                    if (result.get(propertyName).asText().length() > maxLength) {
                        return false;
                    }
                }
            }
        }
        
        return true;
    }
    
    /**
     * Gets the JSON type of a JsonNode.
     */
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
    
    /**
     * Merges two JsonNode results, with the second taking precedence.
     */
    private JsonNode mergeResults(JsonNode base, JsonNode additional) {
        if (base.isObject() && additional.isObject()) {
            ObjectNode merged = (ObjectNode) base.deepCopy();
            Iterator<String> fieldNames = additional.fieldNames();
            while (fieldNames.hasNext()) {
                String fieldName = fieldNames.next();
                merged.set(fieldName, additional.get(fieldName));
            }
            return merged;
        }
        return base;
    }
    
    /**
     * Handles enum schemas by randomly selecting one of the enum values.
     */
    private JsonNode handleEnum(JsonNode schema) {
        JsonNode enumValues = schema.get("enum");
        int index = (int) (Math.random() * enumValues.size());
        return enumValues.get(index);
    }
    
    /**
     * Infers the type from schema properties and generates data.
     */
    private JsonNode inferTypeAndGenerate(JsonNode schema) {
        // Try to infer type from properties
        if (schema.has("properties")) {
            DataGenerator generator = generatorFactory.createGenerator("object", schema);
            return generator.generate();
        }
        
        if (schema.has("items")) {
            DataGenerator generator = generatorFactory.createGenerator("array", schema);
            return generator.generate();
        }
        
        if (schema.has("pattern") || schema.has("format")) {
            DataGenerator generator = generatorFactory.createGenerator("string", schema);
            return generator.generate();
        }
        
        if (schema.has("minimum") || schema.has("maximum")) {
            DataGenerator generator = generatorFactory.createGenerator("number", schema);
            return generator.generate();
        }
        
        // Default to string if we can't infer
        DataGenerator generator = generatorFactory.createGenerator("string", schema);
        return generator.generate();
    }
    
    /**
     * Merges two schemas, with the second schema taking precedence for conflicting properties.
     */
    private JsonNode mergeSchemas(JsonNode schema1, JsonNode schema2) {
        // Simple merge implementation - in a real implementation, you'd want more sophisticated merging
        com.fasterxml.jackson.databind.node.ObjectNode merged = (com.fasterxml.jackson.databind.node.ObjectNode) schema1.deepCopy();
        
        // Add properties from schema2 that don't exist in schema1, but skip $ref
        Iterator<String> fieldNames = schema2.fieldNames();
        while (fieldNames.hasNext()) {
            String fieldName = fieldNames.next();
            if (!fieldName.equals("$ref") && !merged.has(fieldName)) {
                merged.set(fieldName, schema2.get(fieldName));
            }
        }
        
        // Special handling for object properties - merge properties objects
        if (schema1.has("properties") && schema2.has("properties")) {
            com.fasterxml.jackson.databind.node.ObjectNode mergedProperties = 
                (com.fasterxml.jackson.databind.node.ObjectNode) schema1.get("properties").deepCopy();
            
            JsonNode schema2Properties = schema2.get("properties");
            Iterator<String> propertyNames = schema2Properties.fieldNames();
            while (propertyNames.hasNext()) {
                String propertyName = propertyNames.next();
                if (!mergedProperties.has(propertyName)) {
                    mergedProperties.set(propertyName, schema2Properties.get(propertyName));
                }
            }
            
            merged.set("properties", mergedProperties);
        }
        
        return merged;
    }
    
    /**
     * Loads definitions from the definitions node.
     */
    private void loadDefinitions(JsonNode definitionsNode) {
        Iterator<String> fieldNames = definitionsNode.fieldNames();
        while (fieldNames.hasNext()) {
            String fieldName = fieldNames.next();
            String ref = "#/definitions/" + fieldName;
            definitions.put(ref, definitionsNode.get(fieldName));
        }
    }
    
    /**
     * Resolves a JSON Schema reference.
     * 
     * @param ref The reference string (e.g., "#/definitions/User")
     * @param originalSchema The original schema containing the reference
     * @return The resolved schema
     */
    private JsonNode resolveReference(String ref, JsonNode originalSchema) {
        // Handle local references
        if (ref.startsWith("#/")) {
            return resolveLocalReference(ref, originalSchema);
        }
        
        // Handle external references (not fully implemented)
        throw new UnsupportedOperationException("External references not yet supported: " + ref);
    }
    
    /**
     * Resolves a local reference within the same schema.
     * 
     * @param ref The local reference (e.g., "#/definitions/User")
     * @param originalSchema The original schema containing the reference
     * @return The resolved schema
     */
    private JsonNode resolveLocalReference(String ref, JsonNode originalSchema) {
        // Check for circular reference
        if (resolvingRefs.contains(ref)) {
            // Return a placeholder object to break the circular reference
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode placeholder = mapper.createObjectNode();
            placeholder.put("_circular_reference", ref);
            placeholder.put("_warning", "Circular reference detected and resolved");
            return placeholder;
        }
        
        // Add this reference to the resolving set
        resolvingRefs.add(ref);
        
        try {
            // Check if we have this definition cached
            if (definitions.containsKey(ref)) {
                JsonNode resolvedSchema = definitions.get(ref);
                // Merge with any additional properties from the original schema
                JsonNode merged = mergeSchemas(resolvedSchema, originalSchema);
                return merged;
            }
            
            // Try to resolve from root schema if available
            if (rootSchema != null) {
                JsonNode resolvedSchema = resolveFromRoot(ref, rootSchema);
                if (resolvedSchema != null) {
                    // Cache the result
                    definitions.put(ref, resolvedSchema);
                    // Merge with any additional properties from the original schema
                    JsonNode merged = mergeSchemas(resolvedSchema, originalSchema);
                    return merged;
                }
            }
            
            // If we can't resolve the reference, return a placeholder
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode placeholder = mapper.createObjectNode();
            placeholder.put("_unresolved_reference", ref);
            placeholder.put("_error", "Could not resolve reference: " + ref);
            return placeholder;
        } finally {
            // Remove this reference from the resolving set
            resolvingRefs.remove(ref);
        }
    }
    
    /**
     * Resolves a reference from the root schema.
     * 
     * @param ref The reference string
     * @param root The root schema
     * @return The resolved schema or null if not found
     */
    private JsonNode resolveFromRoot(String ref, JsonNode root) {
        if (!ref.startsWith("#/")) {
            return null;
        }
        
        String[] path = ref.substring(2).split("/");
        JsonNode current = root;
        
        for (String segment : path) {
            if (current.has(segment)) {
                current = current.get(segment);
            } else {
                return null;
            }
        }
        
        return current;
    }
    
    /**
     * Resolves and generates fake data from a JSON Schema JsonNode.
     * This is the synchronous version with full dereferencing.
     * 
     * @param schemaNode The JSON Schema as JsonNode
     * @return Generated fake data as JsonNode
     */
    public JsonNode resolve(JsonNode schemaNode) {
        // For now, resolve is the same as generate
        // In a full implementation, this would do complete dereferencing
        return generate(schemaNode);
    }
} 