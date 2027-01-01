package com.itxinfei.core.redis.config;

import org.redisson.api.RedissonClient;
import org.redisson.spring.starter.RedissonAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import com.itxinfei.core.redis.cache.RedisService;
import com.itxinfei.core.redis.lock.LockAspect;
import com.itxinfei.core.redis.lock.LockHandler;
import com.itxinfei.core.redis.lock.RedisLockHandler;
import com.itxinfei.core.redis.lock.RedissonLockHandler;

/**
 * @author itxinfei（心飞为你飞）
 * @date 2024-11-5 22:35
 * @description
 */
@AutoConfiguration
// @AutoConfigureAfter({RedisConfig.class, DataRedisAutoConfiguration.class, RedissonAutoConfigurationV2.class}) 这个是高版本的Redisson
@AutoConfigureAfter({RedisConfig.class, DataRedisAutoConfiguration.class, RedissonAutoConfiguration.class})
public class RedisLockConfig {

    @Bean
    @ConditionalOnBean(RedissonClient.class)
    @ConditionalOnMissingBean(LockHandler.class)
    public LockHandler redissonLockHandler(RedissonClient redissonClient){
        return new RedissonLockHandler(redissonClient);
    }

    @Bean
    @ConditionalOnBean(RedisService.class)
    @ConditionalOnMissingBean(LockHandler.class)
    public LockHandler redisLockHandler(RedisService redisService){
        return new RedisLockHandler(redisService);
    }

    @Bean
    public LockAspect lockAspect(LockHandler lockHandler){
        return new LockAspect(lockHandler);
    }

}
