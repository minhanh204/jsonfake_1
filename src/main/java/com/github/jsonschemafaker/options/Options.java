package com.github.jsonschemafaker.options;

import com.github.jsonschemafaker.FakerConfig;
import java.util.Locale;
import java.util.Random;

/**
 * Comprehensive options for JsonSchemaFaker, similar to the npm package.
 * Provides extensive configuration for fake data generation behavior.
 */
public class Options {
    
    // Basic options
    private Locale locale;
    private boolean useDefaultValues;
    private boolean generateOptionalProperties;
    private boolean useExamples;
    private boolean useEnumValues;
    private boolean generateNullValues;
    private double nullProbability;
    
    // Array options
    private int maxArrayLength;
    private int minArrayLength;
    private boolean uniqueItems;
    
    // String options
    private int maxStringLength;
    private int minStringLength;
    private boolean usePatterns;
    private boolean useFormats;
    
    // Number options
    private boolean useMinimum;
    private boolean useMaximum;
    private boolean useMultipleOf;
    
    // Object options
    private boolean useProperties;
    private boolean useAdditionalProperties;
    private boolean usePatternProperties;
    private boolean useDependencies;
    private boolean usePropertyDependencies;
    
    // Schema options
    private boolean useAllOf;
    private boolean useAnyOf;
    private boolean useOneOf;
    private boolean useIfThenElse;
    private boolean useNot;
    
    // Reference options
    private boolean resolveReferences;
    private boolean useDefinitions;
    private boolean useComponents;
    
    // Faker options
    private boolean useFaker;
    private String fakerLocale;
    private Random random;
    
    // Custom options
    private boolean useCustomGenerators;
    private boolean useCustomFormats;
    private boolean useCustomTypes;
    
    // Validation options
    private boolean validateSchema;
    private boolean strictMode;
    private boolean ignoreUnknownFormats;
    
    /**
     * Creates new Options with default values.
     */
    public Options() {
        this.locale = Locale.ENGLISH;
        this.useDefaultValues = true;
        this.generateOptionalProperties = true;
        this.maxArrayLength = 10;
        this.minArrayLength = 1;
        this.maxStringLength = 100;
        this.minStringLength = 1;
        this.useExamples = true;
        this.useEnumValues = true;
        this.generateNullValues = false;
        this.nullProbability = 0.1;
        this.uniqueItems = false;
        this.usePatterns = true;
        this.useFormats = true;
        this.useMinimum = true;
        this.useMaximum = true;
        this.useMultipleOf = true;
        this.useProperties = true;
        this.useAdditionalProperties = true;
        this.usePatternProperties = true;
        this.useDependencies = true;
        this.usePropertyDependencies = true;
        this.useAllOf = true;
        this.useAnyOf = true;
        this.useOneOf = true;
        this.useIfThenElse = true;
        this.useNot = true;
        this.resolveReferences = true;
        this.useDefinitions = true;
        this.useComponents = true;
        this.useFaker = true;
        this.fakerLocale = "en";
        this.random = new Random();
        this.useCustomGenerators = true;
        this.useCustomFormats = true;
        this.useCustomTypes = true;
        this.validateSchema = false;
        this.strictMode = false;
        this.ignoreUnknownFormats = true;
    }
    
    /**
     * Creates new Options from FakerConfig.
     */
    public Options(FakerConfig config) {
        this();
        this.locale = config.getLocale();
        this.useDefaultValues = config.isUseDefaultValues();
        this.generateOptionalProperties = config.isGenerateOptionalProperties();
        this.maxArrayLength = config.getMaxArrayLength();
        this.minArrayLength = config.getMinArrayLength();
        this.maxStringLength = config.getMaxStringLength();
        this.minStringLength = config.getMinStringLength();
        this.useExamples = config.isUseExamples();
        this.useEnumValues = config.isUseEnumValues();
        this.generateNullValues = config.isGenerateNullValues();
        this.nullProbability = config.getNullProbability();
    }
    
    /**
     * Builder class for Options.
     */
    public static class Builder {
        private final Options options;
        
        public Builder() {
            this.options = new Options();
        }
        
        public Builder(Options options) {
            this.options = new Options();
            // Copy all properties from the provided options
            this.options.locale = options.locale;
            this.options.useDefaultValues = options.useDefaultValues;
            this.options.generateOptionalProperties = options.generateOptionalProperties;
            this.options.maxArrayLength = options.maxArrayLength;
            this.options.minArrayLength = options.minArrayLength;
            this.options.maxStringLength = options.maxStringLength;
            this.options.minStringLength = options.minStringLength;
            this.options.useExamples = options.useExamples;
            this.options.useEnumValues = options.useEnumValues;
            this.options.generateNullValues = options.generateNullValues;
            this.options.nullProbability = options.nullProbability;
            this.options.uniqueItems = options.uniqueItems;
            this.options.usePatterns = options.usePatterns;
            this.options.useFormats = options.useFormats;
            this.options.useMinimum = options.useMinimum;
            this.options.useMaximum = options.useMaximum;
            this.options.useMultipleOf = options.useMultipleOf;
            this.options.useProperties = options.useProperties;
            this.options.useAdditionalProperties = options.useAdditionalProperties;
            this.options.usePatternProperties = options.usePatternProperties;
            this.options.useDependencies = options.useDependencies;
            this.options.usePropertyDependencies = options.usePropertyDependencies;
            this.options.useAllOf = options.useAllOf;
            this.options.useAnyOf = options.useAnyOf;
            this.options.useOneOf = options.useOneOf;
            this.options.useIfThenElse = options.useIfThenElse;
            this.options.useNot = options.useNot;
            this.options.resolveReferences = options.resolveReferences;
            this.options.useDefinitions = options.useDefinitions;
            this.options.useComponents = options.useComponents;
            this.options.useFaker = options.useFaker;
            this.options.fakerLocale = options.fakerLocale;
            this.options.random = options.random;
            this.options.useCustomGenerators = options.useCustomGenerators;
            this.options.useCustomFormats = options.useCustomFormats;
            this.options.useCustomTypes = options.useCustomTypes;
            this.options.validateSchema = options.validateSchema;
            this.options.strictMode = options.strictMode;
            this.options.ignoreUnknownFormats = options.ignoreUnknownFormats;
        }
        
        public Builder locale(Locale locale) {
            this.options.locale = locale;
            return this;
        }
        
        public Builder useDefaultValues(boolean useDefaultValues) {
            this.options.useDefaultValues = useDefaultValues;
            return this;
        }
        
        public Builder generateOptionalProperties(boolean generateOptionalProperties) {
            this.options.generateOptionalProperties = generateOptionalProperties;
            return this;
        }
        
        public Builder maxArrayLength(int maxArrayLength) {
            this.options.maxArrayLength = maxArrayLength;
            return this;
        }
        
        public Builder minArrayLength(int minArrayLength) {
            this.options.minArrayLength = minArrayLength;
            return this;
        }
        
        public Builder maxStringLength(int maxStringLength) {
            this.options.maxStringLength = maxStringLength;
            return this;
        }
        
        public Builder minStringLength(int minStringLength) {
            this.options.minStringLength = minStringLength;
            return this;
        }
        
        public Builder useExamples(boolean useExamples) {
            this.options.useExamples = useExamples;
            return this;
        }
        
        public Builder useEnumValues(boolean useEnumValues) {
            this.options.useEnumValues = useEnumValues;
            return this;
        }
        
        public Builder generateNullValues(boolean generateNullValues) {
            this.options.generateNullValues = generateNullValues;
            return this;
        }
        
        public Builder nullProbability(double nullProbability) {
            this.options.nullProbability = nullProbability;
            return this;
        }
        
        public Builder uniqueItems(boolean uniqueItems) {
            this.options.uniqueItems = uniqueItems;
            return this;
        }
        
        public Builder usePatterns(boolean usePatterns) {
            this.options.usePatterns = usePatterns;
            return this;
        }
        
        public Builder useFormats(boolean useFormats) {
            this.options.useFormats = useFormats;
            return this;
        }
        
        public Builder useMinimum(boolean useMinimum) {
            this.options.useMinimum = useMinimum;
            return this;
        }
        
        public Builder useMaximum(boolean useMaximum) {
            this.options.useMaximum = useMaximum;
            return this;
        }
        
        public Builder useMultipleOf(boolean useMultipleOf) {
            this.options.useMultipleOf = useMultipleOf;
            return this;
        }
        
        public Builder useProperties(boolean useProperties) {
            this.options.useProperties = useProperties;
            return this;
        }
        
        public Builder useAdditionalProperties(boolean useAdditionalProperties) {
            this.options.useAdditionalProperties = useAdditionalProperties;
            return this;
        }
        
        public Builder usePatternProperties(boolean usePatternProperties) {
            this.options.usePatternProperties = usePatternProperties;
            return this;
        }
        
        public Builder useDependencies(boolean useDependencies) {
            this.options.useDependencies = useDependencies;
            return this;
        }
        
        public Builder usePropertyDependencies(boolean usePropertyDependencies) {
            this.options.usePropertyDependencies = usePropertyDependencies;
            return this;
        }
        
        public Builder useAllOf(boolean useAllOf) {
            this.options.useAllOf = useAllOf;
            return this;
        }
        
        public Builder useAnyOf(boolean useAnyOf) {
            this.options.useAnyOf = useAnyOf;
            return this;
        }
        
        public Builder useOneOf(boolean useOneOf) {
            this.options.useOneOf = useOneOf;
            return this;
        }
        
        public Builder useIfThenElse(boolean useIfThenElse) {
            this.options.useIfThenElse = useIfThenElse;
            return this;
        }
        
        public Builder useNot(boolean useNot) {
            this.options.useNot = useNot;
            return this;
        }
        
        public Builder resolveReferences(boolean resolveReferences) {
            this.options.resolveReferences = resolveReferences;
            return this;
        }
        
        public Builder useDefinitions(boolean useDefinitions) {
            this.options.useDefinitions = useDefinitions;
            return this;
        }
        
        public Builder useComponents(boolean useComponents) {
            this.options.useComponents = useComponents;
            return this;
        }
        
        public Builder useFaker(boolean useFaker) {
            this.options.useFaker = useFaker;
            return this;
        }
        
        public Builder fakerLocale(String fakerLocale) {
            this.options.fakerLocale = fakerLocale;
            return this;
        }
        
        public Builder random(Random random) {
            this.options.random = random;
            return this;
        }
        
        public Builder useCustomGenerators(boolean useCustomGenerators) {
            this.options.useCustomGenerators = useCustomGenerators;
            return this;
        }
        
        public Builder useCustomFormats(boolean useCustomFormats) {
            this.options.useCustomFormats = useCustomFormats;
            return this;
        }
        
        public Builder useCustomTypes(boolean useCustomTypes) {
            this.options.useCustomTypes = useCustomTypes;
            return this;
        }
        
        public Builder validateSchema(boolean validateSchema) {
            this.options.validateSchema = validateSchema;
            return this;
        }
        
        public Builder strictMode(boolean strictMode) {
            this.options.strictMode = strictMode;
            return this;
        }
        
        public Builder ignoreUnknownFormats(boolean ignoreUnknownFormats) {
            this.options.ignoreUnknownFormats = ignoreUnknownFormats;
            return this;
        }
        
        public Options build() {
            return this.options;
        }
    }
    
    /**
     * Creates a new builder for Options.
     * 
     * @return A new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * Creates a new builder for Options with existing options.
     * 
     * @param options The existing options to copy from
     * @return A new Builder instance
     */
    public static Builder builder(Options options) {
        return new Builder(options);
    }
    
    // Getters
    public Locale getLocale() { return locale; }
    public boolean isUseDefaultValues() { return useDefaultValues; }
    public boolean isGenerateOptionalProperties() { return generateOptionalProperties; }
    public int getMaxArrayLength() { return maxArrayLength; }
    public int getMinArrayLength() { return minArrayLength; }
    public int getMaxStringLength() { return maxStringLength; }
    public int getMinStringLength() { return minStringLength; }
    public boolean isUseExamples() { return useExamples; }
    public boolean isUseEnumValues() { return useEnumValues; }
    public boolean isGenerateNullValues() { return generateNullValues; }
    public double getNullProbability() { return nullProbability; }
    public boolean isUniqueItems() { return uniqueItems; }
    public boolean isUsePatterns() { return usePatterns; }
    public boolean isUseFormats() { return useFormats; }
    public boolean isUseMinimum() { return useMinimum; }
    public boolean isUseMaximum() { return useMaximum; }
    public boolean isUseMultipleOf() { return useMultipleOf; }
    public boolean isUseProperties() { return useProperties; }
    public boolean isUseAdditionalProperties() { return useAdditionalProperties; }
    public boolean isUsePatternProperties() { return usePatternProperties; }
    public boolean isUseDependencies() { return useDependencies; }
    public boolean isUsePropertyDependencies() { return usePropertyDependencies; }
    public boolean isUseAllOf() { return useAllOf; }
    public boolean isUseAnyOf() { return useAnyOf; }
    public boolean isUseOneOf() { return useOneOf; }
    public boolean isUseIfThenElse() { return useIfThenElse; }
    public boolean isUseNot() { return useNot; }
    public boolean isResolveReferences() { return resolveReferences; }
    public boolean isUseDefinitions() { return useDefinitions; }
    public boolean isUseComponents() { return useComponents; }
    public boolean isUseFaker() { return useFaker; }
    public String getFakerLocale() { return fakerLocale; }
    public Random getRandom() { return random; }
    public boolean isUseCustomGenerators() { return useCustomGenerators; }
    public boolean isUseCustomFormats() { return useCustomFormats; }
    public boolean isUseCustomTypes() { return useCustomTypes; }
    public boolean isValidateSchema() { return validateSchema; }
    public boolean isStrictMode() { return strictMode; }
    public boolean isIgnoreUnknownFormats() { return ignoreUnknownFormats; }
    
    // Setters
    public void setLocale(Locale locale) { this.locale = locale; }
    public void setUseDefaultValues(boolean useDefaultValues) { this.useDefaultValues = useDefaultValues; }
    public void setGenerateOptionalProperties(boolean generateOptionalProperties) { this.generateOptionalProperties = generateOptionalProperties; }
    public void setMaxArrayLength(int maxArrayLength) { this.maxArrayLength = maxArrayLength; }
    public void setMinArrayLength(int minArrayLength) { this.minArrayLength = minArrayLength; }
    public void setMaxStringLength(int maxStringLength) { this.maxStringLength = maxStringLength; }
    public void setMinStringLength(int minStringLength) { this.minStringLength = minStringLength; }
    public void setUseExamples(boolean useExamples) { this.useExamples = useExamples; }
    public void setUseEnumValues(boolean useEnumValues) { this.useEnumValues = useEnumValues; }
    public void setGenerateNullValues(boolean generateNullValues) { this.generateNullValues = generateNullValues; }
    public void setNullProbability(double nullProbability) { this.nullProbability = nullProbability; }
    public void setUniqueItems(boolean uniqueItems) { this.uniqueItems = uniqueItems; }
    public void setUsePatterns(boolean usePatterns) { this.usePatterns = usePatterns; }
    public void setUseFormats(boolean useFormats) { this.useFormats = useFormats; }
    public void setUseMinimum(boolean useMinimum) { this.useMinimum = useMinimum; }
    public void setUseMaximum(boolean useMaximum) { this.useMaximum = useMaximum; }
    public void setUseMultipleOf(boolean useMultipleOf) { this.useMultipleOf = useMultipleOf; }
    public void setUseProperties(boolean useProperties) { this.useProperties = useProperties; }
    public void setUseAdditionalProperties(boolean useAdditionalProperties) { this.useAdditionalProperties = useAdditionalProperties; }
    public void setUsePatternProperties(boolean usePatternProperties) { this.usePatternProperties = usePatternProperties; }
    public void setUseDependencies(boolean useDependencies) { this.useDependencies = useDependencies; }
    public void setUsePropertyDependencies(boolean usePropertyDependencies) { this.usePropertyDependencies = usePropertyDependencies; }
    public void setUseAllOf(boolean useAllOf) { this.useAllOf = useAllOf; }
    public void setUseAnyOf(boolean useAnyOf) { this.useAnyOf = useAnyOf; }
    public void setUseOneOf(boolean useOneOf) { this.useOneOf = useOneOf; }
    public void setUseIfThenElse(boolean useIfThenElse) { this.useIfThenElse = useIfThenElse; }
    public void setUseNot(boolean useNot) { this.useNot = useNot; }
    public void setResolveReferences(boolean resolveReferences) { this.resolveReferences = resolveReferences; }
    public void setUseDefinitions(boolean useDefinitions) { this.useDefinitions = useDefinitions; }
    public void setUseComponents(boolean useComponents) { this.useComponents = useComponents; }
    public void setUseFaker(boolean useFaker) { this.useFaker = useFaker; }
    public void setFakerLocale(String fakerLocale) { this.fakerLocale = fakerLocale; }
    public void setRandom(Random random) { this.random = random; }
    public void setUseCustomGenerators(boolean useCustomGenerators) { this.useCustomGenerators = useCustomGenerators; }
    public void setUseCustomFormats(boolean useCustomFormats) { this.useCustomFormats = useCustomFormats; }
    public void setUseCustomTypes(boolean useCustomTypes) { this.useCustomTypes = useCustomTypes; }
    public void setValidateSchema(boolean validateSchema) { this.validateSchema = validateSchema; }
    public void setStrictMode(boolean strictMode) { this.strictMode = strictMode; }
    public void setIgnoreUnknownFormats(boolean ignoreUnknownFormats) { this.ignoreUnknownFormats = ignoreUnknownFormats; }
} 