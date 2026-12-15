package com.kfyty.loveqq.framework.core.lang;

import com.kfyty.loveqq.framework.core.lang.function.ThrowableRunnable;
import com.kfyty.loveqq.framework.core.lang.function.ThrowableSupplier;
import com.kfyty.loveqq.framework.core.utils.ExceptionUtil;

import java.util.function.Supplier;

/**
 * 描述:
 *
 * @author kfyty725
 * @date 2026/12/15 10:15
 * @email kfyty725@hotmail.com
 */
public class ThreadLocalScopedLocal<T> implements ScopedLocal<T> {
    /**
     * ThreadLocal
     */
    private final ThreadLocal<T> local = new ThreadLocal<>();

    @Override
    public T get() {
        return this.local.get();
    }

    @Override
    public void runWith(T value, ThrowableRunnable runnable) {
        T prev = this.get();
        try {
            this.local.set(value);
            runnable.run();
        } catch (Throwable e) {
            throw ExceptionUtil.wrap(e);
        } finally {
            if (prev == null) {
                this.local.remove();
            } else {
                this.local.set(prev);
            }
        }
    }

    @Override
    public <R> R callWith(T value, ThrowableSupplier<R> supplier) throws Throwable {
        T prev = this.get();
        try {
            this.local.set(value);
            return supplier.get();
        } finally {
            if (prev == null) {
                this.local.remove();
            } else {
                this.local.set(prev);
            }
        }
    }
}
