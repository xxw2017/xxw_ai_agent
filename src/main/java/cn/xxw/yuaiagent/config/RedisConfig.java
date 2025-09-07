package cn.xxw.yuaiagent.config;

import cn.xxw.yuaiagent.serializer.MessageRedisSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis配置类
 * 专门处理Spring AI Message对象的序列化和反序列化
 */
@Configuration
public class RedisConfig {

    /**
     * 配置RedisTemplate
     * 使用自定义的MessageRedisSerializer处理Message对象
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        
        // 使用StringRedisSerializer来序列化和反序列化redis的key值
        template.setKeySerializer(new StringRedisSerializer());
        
        // 使用自定义MessageRedisSerializer来序列化和反序列化redis的value值
        // 专门处理Spring AI的Message对象及其子类
        template.setValueSerializer(new MessageRedisSerializer());
        
        // 设置hash key 和value序列化模式
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new MessageRedisSerializer());
        
        template.afterPropertiesSet();
        return template;
    }
}