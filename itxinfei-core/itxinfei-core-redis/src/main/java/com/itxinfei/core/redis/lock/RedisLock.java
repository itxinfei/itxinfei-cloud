package com.itxinfei.core.redis.lock;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁
 *
 * @author itxinfei（心飞为你飞）
 **/
@Target({ ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RedisLock {

    /**
     * 锁名称
     * <br/>
     * <per>
     *     e.g: 支持EL表达式
     * </per>
     **/
    String name();

    /**
     * 锁类型
     **/
    LockTypeEnum type() default LockTypeEnum.FAIR;

    /**
     * 获取锁的最大等待时间
     * <br/>
     * 默认10秒
     **/
    long waitTime() default 10;

    /**
     * 锁离开时间
     * <br/>
     * 默认50秒
     **/
    long leaveTime() default 50;

    /**
     * 时间单位
     **/
    TimeUnit unit() default TimeUnit.SECONDS;

}
