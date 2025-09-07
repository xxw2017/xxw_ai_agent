package cn.xxw.yuaiagent.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.ai.chat.messages.*;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 专门用于Spring AI Message对象的Redis序列化器
 * 解决Message类及其子类没有默认构造函数的问题
 */
public class MessageRedisSerializer implements RedisSerializer<Object> {

    private final ObjectMapper objectMapper;

    public MessageRedisSerializer() {
        this.objectMapper = createConfiguredObjectMapper();
    }

    /**
     * 创建配置好的ObjectMapper，专门处理Spring AI Message对象
     * @return 配置好的ObjectMapper
     */
    private ObjectMapper createConfiguredObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // 注册自定义模块
        SimpleModule module = new SimpleModule();
        module.addSerializer(Message.class, new MessageSerializer());
        module.addDeserializer(Message.class, new MessageDeserializer());
        
        // 为各种Message类型注册序列化器和反序列化器
        module.addSerializer(UserMessage.class, new UserMessageSerializer());
        module.addDeserializer(UserMessage.class, new UserMessageDeserializer());
        
        module.addSerializer(AssistantMessage.class, new AssistantMessageSerializer());
        module.addDeserializer(AssistantMessage.class, new AssistantMessageDeserializer());
        
        module.addSerializer(SystemMessage.class, new SystemMessageSerializer());
        module.addDeserializer(SystemMessage.class, new SystemMessageDeserializer());

        mapper.registerModule(module);
        
        // 配置ObjectMapper
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);
        mapper.configure(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES, false);
        
        return mapper;
    }

    @Override
    public byte[] serialize(Object object) throws SerializationException {
        if (object == null) {
            return new byte[0];
        }
        try {
            return objectMapper.writeValueAsBytes(object);
        } catch (JsonProcessingException e) {
            throw new SerializationException("Could not serialize message: " + e.getMessage(), e);
        }
    }

    @Override
    public Object deserialize(byte[] bytes) throws SerializationException {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            return objectMapper.readValue(bytes, Object.class);
        } catch (IOException e) {
            throw new SerializationException("Could not deserialize message: " + e.getMessage(), e);
        }
    }

    /**
     * 通用Message序列化器
     */
    private static class MessageSerializer extends JsonSerializer<Message> {
        @Override
        public void serialize(Message message, JsonGenerator gen, SerializerProvider provider) throws IOException {
            gen.writeStartObject();
            gen.writeStringField("@type", message.getClass().getName());
            
            if (message instanceof UserMessage) {
                gen.writeStringField("content", ((UserMessage) message).getText());
            } else if (message instanceof AssistantMessage) {
                gen.writeStringField("content", ((AssistantMessage) message).getText());
            } else if (message instanceof SystemMessage) {
                gen.writeStringField("content", ((SystemMessage) message).getText());
            }
            
            gen.writeEndObject();
        }
    }

    /**
     * 通用Message反序列化器
     */
    private static class MessageDeserializer extends JsonDeserializer<Message> {
        @Override
        public Message deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
            JsonNode node = p.getCodec().readTree(p);
            String type = node.get("@type").asText();
            String content = node.get("content").asText();
            
            try {
                Class<?> clazz = Class.forName(type);
                if (clazz == UserMessage.class) {
                    return new UserMessage(content);
                } else if (clazz == AssistantMessage.class) {
                    return new AssistantMessage(content);
                } else if (clazz == SystemMessage.class) {
                    return new SystemMessage(content);
                } 
            } catch (ClassNotFoundException e) {
                throw new IOException("Unknown message type: " + type, e);
            }
            
            throw new IOException("Unsupported message type: " + type);
        }
    }

    /**
     * UserMessage序列化器
     */
    private static class UserMessageSerializer extends JsonSerializer<UserMessage> {
        @Override
        public void serialize(UserMessage message, JsonGenerator gen, SerializerProvider provider) throws IOException {
            gen.writeStartObject();
            gen.writeStringField("@type", UserMessage.class.getName());
            gen.writeStringField("content", message.getText());
            gen.writeEndObject();
        }
    }

    /**
     * UserMessage反序列化器
     */
    private static class UserMessageDeserializer extends JsonDeserializer<UserMessage> {
        @Override
        public UserMessage deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
            JsonNode node = p.getCodec().readTree(p);
            String content = node.get("content").asText();
            return new UserMessage(content);
        }
    }

    /**
     * AssistantMessage序列化器
     */
    private static class AssistantMessageSerializer extends JsonSerializer<AssistantMessage> {
        @Override
        public void serialize(AssistantMessage message, JsonGenerator gen, SerializerProvider provider) throws IOException {
            gen.writeStartObject();
            gen.writeStringField("@type", AssistantMessage.class.getName());
            gen.writeStringField("content", message.getText());
            gen.writeEndObject();
        }
    }

    /**
     * AssistantMessage反序列化器
     */
    private static class AssistantMessageDeserializer extends JsonDeserializer<AssistantMessage> {
        @Override
        public AssistantMessage deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
            JsonNode node = p.getCodec().readTree(p);
            String content = node.get("content").asText();
            return new AssistantMessage(content);
        }
    }

    /**
     * SystemMessage序列化器
     */
    private static class SystemMessageSerializer extends JsonSerializer<SystemMessage> {
        @Override
        public void serialize(SystemMessage message, JsonGenerator gen, SerializerProvider provider) throws IOException {
            gen.writeStartObject();
            gen.writeStringField("@type", SystemMessage.class.getName());
            gen.writeStringField("content", message.getText());
            gen.writeEndObject();
        }
    }

    /**
     * SystemMessage反序列化器
     */
    private static class SystemMessageDeserializer extends JsonDeserializer<SystemMessage> {
        @Override
        public SystemMessage deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
            JsonNode node = p.getCodec().readTree(p);
            String content = node.get("content").asText();
            return new SystemMessage(content);
        }
    }
    
}