package com.itxinfei.core.redis.lock;

import lombok.RequiredArgsConstructor;
import com.itxinfei.core.redis.cache.RedisService;
import com.itxinfei.core.util.support.ThrowableSupplier;

/**
 * @author itxinfei（心飞为你飞）
 * @date 2024/11/5 17:57
 */
@RequiredArgsConstructor
public class RedisLockHandler implements LockHandler{

    private final RedisService redisService;

    /**
     * lock具体实现
     *
     * @param lockDto 锁参数
     * @param supplier   锁的执行内容
     * @return 执行内容
     * @author itxinfei（心飞为你飞）
     **/
    @Override
    public <V> V lock(LockDto lockDto, ThrowableSupplier<V> supplier) {
        return redisService.lockOps().lock(lockDto.name(), lockDto.waitTime(),
                lockDto.leaveTime(), lockDto.unit(), supplier, "数据处理中，不可重复请求");
    }

}
