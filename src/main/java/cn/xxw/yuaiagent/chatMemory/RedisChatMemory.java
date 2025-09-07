package cn.xxw.yuaiagent.chatMemory;

import cn.xxw.yuaiagent.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 基于Redis的聊天记忆实现
 */
@Slf4j
@Component
public class RedisChatMemory implements ChatMemory {
    
    private static final String CHAT_MEMORY_KEY_PREFIX = "chat:memory:";
    private static final int DEFAULT_EXPIRATION = 60 * 60 * 24; // 默认过期时间24小时
    
    private final RedisUtils redisUtils;
    
    public RedisChatMemory(RedisUtils redisUtils) {
        this.redisUtils = redisUtils;
    }
    
    @Override
    public void add(String conversationId, Message message) {
        try {
            if (message == null) {
                log.warn("Attempted to add null message to conversation {}", conversationId);
                return;
            }
            
            String key = getKey(conversationId);
            redisUtils.lPush(key, message);
            // 设置过期时间
            redisUtils.expire(key, DEFAULT_EXPIRATION);
            log.debug("Added message of type {} to conversation {}", message.getClass().getSimpleName(), conversationId);
        } catch (Exception e) {
            log.error("Error adding message to Redis: {}", e.getMessage(), e);
        }
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        try {
            if (messages.isEmpty()) {
                log.warn("Attempted to add null or empty messages list to conversation {}", conversationId);
                return;
            }
            
            String key = getKey(conversationId);
            int validMessageCount = 0;
            
            for (Message message : messages) {
                if (message != null) {
                    redisUtils.lPush(key, message);
                    validMessageCount++;
                } else {
                    log.warn("Found null message in list for conversation {}", conversationId);
                }
            }
            
            // 设置过期时间
            redisUtils.expire(key, DEFAULT_EXPIRATION);
            log.debug("Added {} valid messages to conversation {}", validMessageCount, conversationId);
        } catch (Exception e) {
            log.error("Error adding messages to Redis: {}", e.getMessage(), e);
        }
    }

    /**
     * 从Redis获取聊天记忆
     * @param conversationId 对话ID
     * @return 消息列表
     */
    @Override
    public List<Message> get(String conversationId) {
        try {
            String key = getKey(conversationId);
            List<Object> objects = redisUtils.lRange(key, 0, -1);
            List<Message> messages = new ArrayList<>();
            
            if (objects == null || objects.isEmpty()) {
                log.debug("No messages found for conversationId: {}", conversationId);
                return messages;
            }
            
            log.debug("Retrieved {} objects from Redis for conversationId: {}", objects.size(), conversationId);
            
            for (Object obj : objects) {
                try {
                    if (obj == null) {
                        log.warn("Found null object in Redis list for conversationId: {}", conversationId);
                        continue;
                    }
                    
                    // 直接检查是否为Message类型
                    if (obj instanceof Message) {
                        messages.add((Message) obj);
                        log.debug("Added message of type {} to conversation", obj.getClass().getSimpleName());
                    } 
                    // 处理可能是Map类型的情况（旧数据兼容）
                    else if (obj instanceof Map) {
                        log.debug("Found Map object in Redis list for conversationId: {}. Attempting to convert to Message.", conversationId);
                        try {
                            Message message = convertMapToMessage((Map<?, ?>) obj);
                            if (message != null) {
                                messages.add(message);
                                log.debug("Successfully converted Map to Message of type {} for conversationId: {}", 
                                        message.getClass().getSimpleName(), conversationId);
                            } else {
                                log.warn("Failed to convert Map to Message for conversationId: {}", conversationId);
                            }
                        } catch (Exception e) {
                            log.error("Error converting Map to Message for conversationId: {}. Error: {}", 
                                    conversationId, e.getMessage(), e);
                        }
                    } 
                    // 其他类型对象
                    else {
                        log.warn("Found unexpected object type {} in Redis list for conversationId: {}. Skipping.", 
                                obj.getClass().getName(), conversationId);
                    }
                } catch (ClassCastException e) {
                    log.error("Failed to cast object to Message for conversationId: {}. Error: {}", 
                             conversationId, e.getMessage(), e);
                } catch (Exception e) {
                    log.error("Unexpected error processing object from Redis for conversationId: {}. Error: {}", 
                             conversationId, e.getMessage(), e);
                }
            }
            
            log.debug("Returning {} valid messages for conversationId: {}", messages.size(), conversationId);
            return messages;
        } catch (Exception e) {
            log.error("Error getting messages from Redis: {}", e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public void clear(String conversationId) {
        try {
            String key = getKey(conversationId);
            redisUtils.delete(key);
            log.debug("Cleared conversation {}", conversationId);
        } catch (Exception e) {
            log.error("Error clearing messages from Redis: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 将Map对象转换为Message对象
     * 用于处理旧数据或反序列化失败的情况
     * @param map 包含Message数据的Map
     * @return 转换后的Message对象，如果转换失败则返回null
     */
    private Message convertMapToMessage(Map<?, ?> map) {
        if (map == null || map.isEmpty()) {
            log.warn("Cannot convert null or empty map to Message");
            return null;
        }
        
        try {
            // 获取类型信息
            Object typeObj = map.get("@type");
            if (typeObj == null) {
                log.warn("Map does not contain @type field, cannot determine Message type");
                return null;
            }
            
            String messageType = typeObj.toString();
            Object contentObj = map.get("content");
            
            if (contentObj == null) {
                log.warn("Map does not contain content field");
                return null;
            }
            
            String content = contentObj.toString();
            
            // 根据类型创建相应的Message对象
            if (messageType.contains("UserMessage")) {
                return new UserMessage(content);
            } else if (messageType.contains("AssistantMessage")) {
                return new AssistantMessage(content);
            } else if (messageType.contains("SystemMessage")) {
                return new SystemMessage(content);
            } else {
                log.warn("Unknown message type: {}", messageType);
                return null;
            }
        } catch (Exception e) {
            log.error("Error converting Map to Message: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 获取Redis中存储的key
     *
     * @param conversationId 会话ID
     * @return Redis key
     */
    private String getKey(String conversationId) {
        return CHAT_MEMORY_KEY_PREFIX + conversationId;
    }
}
