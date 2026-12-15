package com.kfyty.loveqq.framework.core.lang;

import com.kfyty.loveqq.framework.core.lang.function.ThrowableRunnable;
import com.kfyty.loveqq.framework.core.lang.function.ThrowableSupplier;
import com.kfyty.loveqq.framework.core.utils.ExceptionUtil;

import java.lang.ScopedValue;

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
    public void runWith(T value, ThrowableRunnable runnable) {
        ScopedValue.where(VALUE, value).run(() -> {
            try {
                runnable.run();
            } catch (Throwable e) {
                throw ExceptionUtil.wrap(e);
            }
        });
    }

    @Override
    public <R> R callWith(T value, ThrowableSupplier<R> supplier) throws Throwable {
        return ScopedValue.where(VALUE, value).call(supplier::get);
    }
}
