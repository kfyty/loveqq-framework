package com.kfyty.loveqq.framework.core.lang;

import com.kfyty.loveqq.framework.core.lang.function.ThrowableRunnable;
import com.kfyty.loveqq.framework.core.lang.function.ThrowableSupplier;
import com.kfyty.loveqq.framework.core.utils.ReflectUtil;

import java.lang.ScopedValue;

/**
 * 描述: 抽象 {@link ThreadLocal} 和 {@link ScopedValue}
 *
 * @author kfyty725
 * @date 2026/12/15 10:06
 * @email kfyty725@hotmail.com
 */
public interface ScopedLocal<T> {
    /**
     * {@link ScopedValue} 是否可用
     */
    boolean SCOPED_VALUE_AVAILABLE = ReflectUtil.isPresent("java.lang.ScopedValue");

    /**
     * 获取设置的值
     *
     * @return 值，可能为空
     */
    T get();

    /**
     * 运行逻辑，将自动清理
     *
     * @param value    值
     * @param runnable 任务
     */
    void runWith(T value, ThrowableRunnable runnable);

    /**
     * 运行逻辑，将自动清理
     *
     * @param value    值
     * @param supplier 任务
     */
    <R> R callWith(T value, ThrowableSupplier<R> supplier) throws Throwable;

    /**
     * 创建一个实例
     *
     * @return 实例
     */
    static <T> ScopedLocal<T> create() {
        return SCOPED_VALUE_AVAILABLE ? new ScopedValueScopedLocal<>() : new ThreadLocalScopedLocal<>();
    }
}
