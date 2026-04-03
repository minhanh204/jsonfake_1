package com.github.jsonschemafaker;

import java.util.Locale;

/**
 * Configuration class for JsonSchemaFaker.
 * Provides various options to customize the fake data generation behavior.
 */
public class FakerConfig {
    
    private Locale locale;
    private boolean useDefaultValues;
    private boolean generateOptionalProperties;
    private int maxArrayLength;
    private int minArrayLength;
    private int maxStringLength;
    private int minStringLength;
    private boolean useExamples;
    private boolean useEnumValues;
    private boolean generateNullValues;
    private double nullProbability;
    
    /**
     * Creates a new FakerConfig with default settings.
     */
    public FakerConfig() {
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
    }
    
    /**
     * Creates a new FakerConfig with custom settings.
     */
    public FakerConfig(Locale locale, boolean useDefaultValues, boolean generateOptionalProperties,
                       int maxArrayLength, int minArrayLength, int maxStringLength, int minStringLength,
                       boolean useExamples, boolean useEnumValues, boolean generateNullValues, double nullProbability) {
        this.locale = locale;
        this.useDefaultValues = useDefaultValues;
        this.generateOptionalProperties = generateOptionalProperties;
        this.maxArrayLength = maxArrayLength;
        this.minArrayLength = minArrayLength;
        this.maxStringLength = maxStringLength;
        this.minStringLength = minStringLength;
        this.useExamples = useExamples;
        this.useEnumValues = useEnumValues;
        this.generateNullValues = generateNullValues;
        this.nullProbability = nullProbability;
    }
    
    /**
     * Builder class for FakerConfig.
     */
    public static class Builder {
        private Locale locale = Locale.ENGLISH;
        private boolean useDefaultValues = true;
        private boolean generateOptionalProperties = true;
        private int maxArrayLength = 10;
        private int minArrayLength = 1;
        private int maxStringLength = 100;
        private int minStringLength = 1;
        private boolean useExamples = true;
        private boolean useEnumValues = true;
        private boolean generateNullValues = false;
        private double nullProbability = 0.1;
        
        public Builder locale(Locale locale) {
            this.locale = locale;
            return this;
        }
        
        public Builder useDefaultValues(boolean useDefaultValues) {
            this.useDefaultValues = useDefaultValues;
            return this;
        }
        
        public Builder generateOptionalProperties(boolean generateOptionalProperties) {
            this.generateOptionalProperties = generateOptionalProperties;
            return this;
        }
        
        public Builder maxArrayLength(int maxArrayLength) {
            this.maxArrayLength = maxArrayLength;
            return this;
        }
        
        public Builder minArrayLength(int minArrayLength) {
            this.minArrayLength = minArrayLength;
            return this;
        }
        
        public Builder maxStringLength(int maxStringLength) {
            this.maxStringLength = maxStringLength;
            return this;
        }
        
        public Builder minStringLength(int minStringLength) {
            this.minStringLength = minStringLength;
            return this;
        }
        
        public Builder useExamples(boolean useExamples) {
            this.useExamples = useExamples;
            return this;
        }
        
        public Builder useEnumValues(boolean useEnumValues) {
            this.useEnumValues = useEnumValues;
            return this;
        }
        
        public Builder generateNullValues(boolean generateNullValues) {
            this.generateNullValues = generateNullValues;
            return this;
        }
        
        public Builder nullProbability(double nullProbability) {
            this.nullProbability = nullProbability;
            return this;
        }
        
        public FakerConfig build() {
            return new FakerConfig(locale, useDefaultValues, generateOptionalProperties,
                    maxArrayLength, minArrayLength, maxStringLength, minStringLength,
                    useExamples, useEnumValues, generateNullValues, nullProbability);
        }
    }
    
    /**
     * Creates a new builder for FakerConfig.
     * 
     * @return A new Builder instance
     */
    public static Builder builder() {
        return new Builder();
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
} 