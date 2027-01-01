package com.itxinfei.core.redis.config;

import org.redisson.spring.starter.RedissonAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import com.itxinfei.core.redis.log.RedisLog;
import com.itxinfei.core.redis.properties.RedisProperties;
import com.itxinfei.core.redis.serializer.CodecRedisSerializer;

/**
 * Redis 日志
 *
 * @author itxinfei（心飞为你飞）
 * @date 2024-11-7 22:30
 */
@AutoConfiguration
//@AutoConfigureAfter({RedisConfig.class, DataRedisAutoConfiguration.class, RedissonAutoConfigurationV2.class})  这个是高版本的Redisson
@AutoConfigureAfter({RedisConfig.class, DataRedisAutoConfiguration.class, RedissonAutoConfiguration.class})
@ConditionalOnBean(RedisProperties.class)
public class RedisLogConfig {

    @Bean
    @ConditionalOnBean(name = "redisTemplate")
    @ConditionalOnMissingBean
    public RedisLog redisLog(RedisProperties redisProperties, CodecRedisSerializer redisSerializer){
        return new RedisLog(redisProperties, redisSerializer);
    }

}
