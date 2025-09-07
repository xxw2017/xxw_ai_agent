package cn.xxw.yuaiagent.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis工具类
 */
@Slf4j
@Component
public class RedisUtils {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisUtils(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 设置缓存
     *
     * @param key   键
     * @param value 值
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            log.error("Redis set error: {}", e.getMessage(), e);
        }
    }

    /**
     * 设置缓存并设置过期时间
     *
     * @param key     键
     * @param value   值
     * @param timeout 过期时间（秒）
     */
    public void set(String key, Object value, long timeout) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Redis set with timeout error: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取缓存
     *
     * @param key 键
     * @return 值
     */
    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("Redis get error: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 删除缓存
     *
     * @param key 键
     */
    public void delete(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.error("Redis delete error: {}", e.getMessage(), e);
        }
    }

    /**
     * 批量删除缓存
     *
     * @param keys 键集合
     */
    public void delete(Collection<String> keys) {
        try {
            redisTemplate.delete(keys);
        } catch (Exception e) {
            log.error("Redis batch delete error: {}", e.getMessage(), e);
        }
    }

    /**
     * 设置过期时间
     *
     * @param key     键
     * @param timeout 过期时间（秒）
     * @return 是否成功
     */
    public boolean expire(String key, long timeout) {
        try {
            return Boolean.TRUE.equals(redisTemplate.expire(key, timeout, TimeUnit.SECONDS));
        } catch (Exception e) {
            log.error("Redis expire error: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 获取过期时间
     *
     * @param key 键
     * @return 过期时间（秒）
     */
    public long getExpire(String key) {
        try {
            Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            return expire != null ? expire : -1;
        } catch (Exception e) {
            log.error("Redis getExpire error: {}", e.getMessage(), e);
            return -1;
        }
    }

    /**
     * 判断key是否存在
     *
     * @param key 键
     * @return 是否存在
     */
    public boolean hasKey(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("Redis hasKey error: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 递增
     *
     * @param key   键
     * @param delta 递增因子
     * @return 递增后的值
     */
    public long incr(String key, long delta) {
        try {
            Long increment = redisTemplate.opsForValue().increment(key, delta);
            return increment != null ? increment : 0;
        } catch (Exception e) {
            log.error("Redis incr error: {}", e.getMessage(), e);
            return 0;
        }
    }

    /**
     * 递减
     *
     * @param key   键
     * @param delta 递减因子
     * @return 递减后的值
     */
    public long decr(String key, long delta) {
        try {
            Long decrement = redisTemplate.opsForValue().decrement(key, delta);
            return decrement != null ? decrement : 0;
        } catch (Exception e) {
            log.error("Redis decr error: {}", e.getMessage(), e);
            return 0;
        }
    }

    // Hash操作

    /**
     * 设置Hash缓存
     *
     * @param key     键
     * @param hashKey hash键
     * @param value   值
     */
    public void hSet(String key, String hashKey, Object value) {
        try {
            redisTemplate.opsForHash().put(key, hashKey, value);
        } catch (Exception e) {
            log.error("Redis hSet error: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取Hash缓存
     *
     * @param key     键
     * @param hashKey hash键
     * @return 值
     */
    public Object hGet(String key, String hashKey) {
        try {
            return redisTemplate.opsForHash().get(key, hashKey);
        } catch (Exception e) {
            log.error("Redis hGet error: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 设置整个Hash缓存
     *
     * @param key 键
     * @param map 对应多个键值
     */
    public void hSetAll(String key, Map<String, Object> map) {
        try {
            redisTemplate.opsForHash().putAll(key, map);
        } catch (Exception e) {
            log.error("Redis hSetAll error: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取整个Hash缓存
     *
     * @param key 键
     * @return 对应多个键值
     */
    public Map<Object, Object> hGetAll(String key) {
        try {
            return redisTemplate.opsForHash().entries(key);
        } catch (Exception e) {
            log.error("Redis hGetAll error: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 删除Hash缓存中的值
     *
     * @param key      键
     * @param hashKeys hash键数组
     */
    public void hDelete(String key, Object... hashKeys) {
        try {
            redisTemplate.opsForHash().delete(key, hashKeys);
        } catch (Exception e) {
            log.error("Redis hDelete error: {}", e.getMessage(), e);
        }
    }

    /**
     * 判断Hash缓存中是否有该键的值
     *
     * @param key     键
     * @param hashKey hash键
     * @return 是否存在
     */
    public boolean hHasKey(String key, String hashKey) {
        try {
            return redisTemplate.opsForHash().hasKey(key, hashKey);
        } catch (Exception e) {
            log.error("Redis hHasKey error: {}", e.getMessage(), e);
            return false;
        }
    }

    // List操作

    /**
     * 将值放入List缓存
     *
     * @param key   键
     * @param value 值
     */
    public void lPush(String key, Object value) {
        try {
            redisTemplate.opsForList().rightPush(key, value);
        } catch (Exception e) {
            log.error("Redis lPush error: {}", e.getMessage(), e);
        }
    }

    /**
     * 将值放入List缓存头部
     *
     * @param key   键
     * @param value 值
     */
    public void lPushLeft(String key, Object value) {
        try {
            redisTemplate.opsForList().leftPush(key, value);
        } catch (Exception e) {
            log.error("Redis lPushLeft error: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取List缓存
     * 专门处理Spring AI Message对象的序列化和反序列化
     * @param key   键
     * @param start 开始
     * @param end   结束 0到-1代表所有值
     * @return 值列表
     */
    public List<Object> lRange(String key, long start, long end) {
        try {
            log.debug("Retrieving list from Redis with key: {}, range: {} to {}", key, start, end);
            List<Object> result = redisTemplate.opsForList().range(key, start, end);
            
            if (result == null) {
                log.debug("No data found in Redis for key: {}", key);
                return null;
            }
            
            log.debug("Retrieved {} objects from Redis for key: {}", result.size(), key);
            
            // 检查反序列化后的对象类型
            for (Object obj : result) {
                if (obj != null) {
                    log.debug("Object type: {}", obj.getClass().getName());
                }
            }
            
            return result;
        } catch (Exception e) {
            log.error("Redis lRange error for key {}: {}. Stack trace: {}", key, e.getMessage(), getStackTraceAsString(e));
            return null;
        }
    }
    
    /**
     * 将异常堆栈转换为字符串
     * @param e 异常对象
     * @return 堆栈字符串
     */
    private String getStackTraceAsString(Exception e) {
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append("\n\tat ").append(element.toString());
        }
        return sb.toString();
    }

    /**
     * 获取List缓存长度
     *
     * @param key 键
     * @return 长度
     */
    public long lSize(String key) {
        try {
            Long size = redisTemplate.opsForList().size(key);
            return size != null ? size : 0;
        } catch (Exception e) {
            log.error("Redis lSize error: {}", e.getMessage(), e);
            return 0;
        }
    }

    // Set操作

    /**
     * 将值放入Set缓存
     *
     * @param key    键
     * @param values 值
     */
    public void sAdd(String key, Object... values) {
        try {
            redisTemplate.opsForSet().add(key, values);
        } catch (Exception e) {
            log.error("Redis sAdd error: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取Set缓存
     *
     * @param key 键
     * @return 值集合
     */
    public Set<Object> sMembers(String key) {
        try {
            return redisTemplate.opsForSet().members(key);
        } catch (Exception e) {
            log.error("Redis sMembers error: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 判断Set缓存中是否有该值
     *
     * @param key   键
     * @param value 值
     * @return 是否存在
     */
    public boolean sIsMember(String key, Object value) {
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, value));
        } catch (Exception e) {
            log.error("Redis sIsMember error: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 获取Set缓存长度
     *
     * @param key 键
     * @return 长度
     */
    public long sSize(String key) {
        try {
            Long size = redisTemplate.opsForSet().size(key);
            return size != null ? size : 0;
        } catch (Exception e) {
            log.error("Redis sSize error: {}", e.getMessage(), e);
            return 0;
        }
    }

    /**
     * 删除Set缓存中的值
     *
     * @param key    键
     * @param values 值
     */
    public void sRemove(String key, Object... values) {
        try {
            redisTemplate.opsForSet().remove(key, values);
        } catch (Exception e) {
            log.error("Redis sRemove error: {}", e.getMessage(), e);
        }
    }
}