package com.kfyty.loveqq.framework.core.lang.util.concurrent;

import com.kfyty.loveqq.framework.core.thread.TaskDecorator;
import lombok.Getter;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * 描述: 可调度的线程池包装器
 *
 * @author kfyty725
 * @date 2024/4/06 18:46
 * @email kfyty725@hotmail.com
 */
@Getter
public class DecorateScheduledExecutorService extends DecorateExecutorService implements ScheduledExecutorService {
    /**
     * 包装的线程池
     */
    protected final ScheduledExecutorService delegate;

    /**
     * 构造器
     *
     * @param delegate 包装目标线程池
     */
    public DecorateScheduledExecutorService(ScheduledExecutorService delegate) {
        super(delegate);
        this.delegate = delegate;
    }

    @Override
    public DecorateScheduledExecutorService addDecorator(TaskDecorator taskDecorator) {
        super.addDecorator(taskDecorator);
        return this;
    }

    public DecorateScheduledExecutorService addDecorators(List<TaskDecorator> taskDecorators) {
        this.taskDecorators.addAll(taskDecorators);
        return this;
    }

    @Override
    public ScheduledFuture<?> schedule(Runnable command, long delay, TimeUnit unit) {
        return delegate.schedule(wrap(command), delay, unit);
    }

    @Override
    public <V> ScheduledFuture<V> schedule(Callable<V> callable, long delay, TimeUnit unit) {
        return delegate.schedule(wrap(callable), delay, unit);
    }

    @Override
    public ScheduledFuture<?> scheduleAtFixedRate(Runnable command, long initialDelay, long period, TimeUnit unit) {
        return delegate.scheduleAtFixedRate(wrap(command), initialDelay, period, unit);
    }

    @Override
    public ScheduledFuture<?> scheduleWithFixedDelay(Runnable command, long initialDelay, long delay, TimeUnit unit) {
        return delegate.scheduleWithFixedDelay(wrap(command), initialDelay, delay, unit);
    }
}
