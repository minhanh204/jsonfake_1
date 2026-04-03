package com.github.jsonschemafaker.generators;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.jsonschemafaker.FakerConfig;
import com.github.jsonschemafaker.options.Options;
import com.github.javafaker.Faker;

// import java.text.SimpleDateFormat;
// import java.util.Date;
import java.util.Random;
import java.util.regex.Pattern;

/**
 * Generator for string values based on JSON Schema string constraints.
 * Đã sửa lỗi định dạng ngày tháng và email cho MongoDB.
 */
public class StringGenerator implements DataGenerator {
    @SuppressWarnings("unused")
    private final FakerConfig config;
    private final JsonNode schema;
    private final Options options;
    private final Faker faker;
    private final Random random;
    private final GeneratorFactory generatorFactory;
    
    public StringGenerator(FakerConfig config, JsonNode schema) {
        this.config = config;
        this.schema = schema;
        this.options = new Options(config);
        this.faker = new Faker(config.getLocale());
        this.random = new Random();
        this.generatorFactory = null;
    }
    
    public StringGenerator(FakerConfig config, JsonNode schema, Options options, Faker faker) {
        this.config = config;
        this.schema = schema;
        this.options = options;
        this.faker = faker;
        this.random = new Random();
        this.generatorFactory = null;
    }
    
    public StringGenerator(FakerConfig config, JsonNode schema, Options options, Faker faker, GeneratorFactory generatorFactory) {
        this.config = config;
        this.schema = schema;
        this.options = options;
        this.faker = faker;
        this.random = new Random();
        this.generatorFactory = generatorFactory;
    }
    
    @Override
    public JsonNode generate() {
        if (schema.has("allOf") || schema.has("anyOf") || schema.has("oneOf") || schema.has("if")) {
            if (generatorFactory != null) {
                SchemaGenerator schemaGenerator = new SchemaGenerator(generatorFactory);
                return schemaGenerator.generate(schema);
            }
        }
        
        if (schema.has("const")) {
            return schema.get("const");
        }
        
        if (options.isUseDefaultValues() && schema.has("default")) {
            return schema.get("default");
        }
        
        if (options.isUseEnumValues() && schema.has("enum")) {
            JsonNode enumValues = schema.get("enum");
            int index = random.nextInt(enumValues.size());
            return enumValues.get(index);
        }
        
        if (options.isUseExamples() && schema.has("examples")) {
            JsonNode examples = schema.get("examples");
            int index = random.nextInt(examples.size());
            return examples.get(index);
        }
        
        if (options.isUseFormats() && schema.has("format")) {
            return generateByFormat(schema.get("format").asText());
        }
        
        if (options.isUsePatterns() && schema.has("pattern")) {
            return generateByPattern(schema.get("pattern").asText());
        }
        
        return generateByLength();
    }
    
    @Override
    public String getType() {
        return "string";
    }
    
    @Override
    public boolean canHandle(JsonNode schema) {
        return schema.has("type") && "string".equals(schema.get("type").asText());
    }
    
    private JsonNode generateByFormat(String format) {
        if (options.isUseCustomFormats() && generatorFactory != null) {
            JsonSchemaFaker.CustomGenerator customFormat = generatorFactory.getCustomFormat(format);
            if (customFormat != null) {
                return customFormat.generate(schema, options);
            }
        }
        
        if (!options.isUseFaker()) {
            return generateByLength();
        }
        
        //SimpleDateFormat vnDateFormat = new SimpleDateFormat("dd/MM/yyyy");

switch (format.toLowerCase()) {
            case "date-time":
                return new TextNode(faker.date().birthday().toString());
            case "date":
                return new TextNode(faker.date().birthday().toString().split(" ")[0]);
            case "time":
                return new TextNode(faker.date().birthday().toString().split(" ")[1]);
            case "email":
                return new TextNode(faker.internet().emailAddress());
            case "hostname":
                return new TextNode(faker.internet().domainName());
            case "ipv4":
                return new TextNode(faker.internet().ipV4Address());
            case "ipv6":
                return new TextNode(faker.internet().ipV6Address());
            case "uri":
                return new TextNode(faker.internet().url());
            case "uri-reference":
                return new TextNode("/" + faker.lorem().word());
            case "uuid":
                return new TextNode(faker.internet().uuid());
            case "password":
                return new TextNode(faker.internet().password());
            case "phone":
                return new TextNode(faker.phoneNumber().phoneNumber());
            case "name":
                return new TextNode(faker.name().fullName());
            case "address":
                return new TextNode(faker.address().fullAddress());
            case "company":
                return new TextNode(faker.company().name());
            case "job":
                return new TextNode(faker.job().title());
            case "lorem":
                return new TextNode(faker.lorem().sentence());
            default:
                return generateByLength();
        }
    }
    
    private JsonNode generateByPattern(String pattern) {
        try {
            Pattern.compile(pattern);
            return new TextNode(faker.lorem().word());
        } catch (Exception e) {
            return generateByLength();
        }
    }
    
    private JsonNode generateByLength() {
        int minLength = options.getMinStringLength();
        int maxLength = options.getMaxStringLength();
        if (schema.has("minLength")) minLength = Math.max(minLength, schema.get("minLength").asInt());
        if (schema.has("maxLength")) maxLength = Math.min(maxLength, schema.get("maxLength").asInt());
        if (minLength > maxLength) minLength = maxLength;
        if (minLength == 0 && maxLength == 0) return new TextNode("");
        
        int length = random.nextInt(maxLength - minLength + 1) + minLength;
        String generated = options.isUseFaker() ? faker.lorem().characters(length) : generateSimpleString(length);
        return new TextNode(generated);
    }
    
    private String generateSimpleString(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}