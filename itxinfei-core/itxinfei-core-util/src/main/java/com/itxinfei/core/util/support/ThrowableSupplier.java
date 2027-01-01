package com.itxinfei.core.util.support;

/**
 * @author itxinfei（心飞为你飞）
 * @date 2024/11/5 18:06
 */
@FunctionalInterface
public interface ThrowableSupplier<T> {

    /**
     *
     * Gets a result.
     *
     * @return a result
     */
    T get() throws Throwable;

}
