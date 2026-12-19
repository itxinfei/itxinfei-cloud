package com.itxinfei.core.redis.lock;

import com.itxinfei.core.util.support.ThrowableSupplier;

/**
 * @author itxinfei
 * @date 2024/11/5 17:51
 */
public interface LockHandler {

    /**
     * lock具体实现
     * @author itxinfei
     * @param lockDto 锁参数
     * @param supplier 锁的执行内容
     * @return
     **/
    <V> V lock(LockDto lockDto, ThrowableSupplier<V> supplier) throws Throwable;
}
