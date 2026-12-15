package com.kfyty.loveqq.framework.core.lang;

import java.lang.ScopedValue;
import java.util.function.Supplier;

/**
 * 描述:
 *
 * @author kfyty725
 * @date 2026/12/15 10:32
 * @email kfyty725@hotmail.com
 */
public class ScopedValueScopedLocal<T> implements ScopedLocal<T> {
    /**
     * ScopedValue
     */
    private final ScopedValue<T> VALUE = ScopedValue.newInstance();

    @Override
    public T get() {
        return VALUE.isBound() ? VALUE.get() : null;
    }

    @Override
    public void runWith(T value, Runnable runnable) {
        ScopedValue.where(VALUE, value).run(runnable);
    }

    @Override
    public <R> R callWith(T value, Supplier<R> supplier) {
        return ScopedValue.where(VALUE, value).call(supplier::get);
    }
}
