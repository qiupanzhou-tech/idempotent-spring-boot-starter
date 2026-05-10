package com.zqp.util;

import com.zqp.config.IdempotentProperties;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class IdempotentTokenUtil {

    private final StringRedisTemplate stringRedisTemplate;
    private final IdempotentProperties properties;

    public IdempotentTokenUtil(StringRedisTemplate stringRedisTemplate, IdempotentProperties properties) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.properties = properties;
    }

    public String createToken() {
        String token = UUID.randomUUID().toString().replace("-", "");
        String key = properties.getKeyPrefix() + ":token:" + token;
        stringRedisTemplate.opsForValue().set(key, "1", properties.getTokenExpireMinutes(), TimeUnit.MINUTES);
        return token;
    }

    public boolean checkToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        String key = properties.getKeyPrefix() + ":token:" + token;
        Boolean exist = stringRedisTemplate.hasKey(key);
        if (exist != null && exist) {
            stringRedisTemplate.delete(key);
            return true;
        }
        return false;
    }
}
