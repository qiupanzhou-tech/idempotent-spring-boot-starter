package com.zqp.config;

import com.zqp.aop.IdempotentAspect;
import com.zqp.util.IdempotentTokenUtil;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
@ConditionalOnClass(StringRedisTemplate.class)
@EnableConfigurationProperties(IdempotentProperties.class)
public class IdempotentAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public IdempotentTokenUtil idempotentTokenUtil(StringRedisTemplate stringRedisTemplate,
                                                    IdempotentProperties properties) {
        return new IdempotentTokenUtil(stringRedisTemplate, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public IdempotentAspect idempotentAspect(StringRedisTemplate stringRedisTemplate,
                                              IdempotentTokenUtil idempotentTokenUtil,
                                              IdempotentProperties properties) {
        return new IdempotentAspect(stringRedisTemplate, idempotentTokenUtil, properties);
    }
}
