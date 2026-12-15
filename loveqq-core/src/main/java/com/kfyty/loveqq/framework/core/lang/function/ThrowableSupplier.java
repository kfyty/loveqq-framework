package com.kfyty.loveqq.framework.core.lang.function;

/**
 * 描述:
 *
 * @author kfyty725
 * @date 2026/12/15 11:36
 * @email kfyty725@hotmail.com
 */
@FunctionalInterface
public interface ThrowableSupplier<T> {
    /**
     * 获取结果
     *
     * @return 值
     */
    T get() throws Throwable;
}
