package com.kfyty.loveqq.framework.core.thread;

import com.kfyty.loveqq.framework.core.lang.util.concurrent.VirtualThreadExecutorHolder;
import com.kfyty.loveqq.framework.core.utils.CompletableFutureUtil;

import java.util.concurrent.Callable;

/**
 * 描述: 虚拟线程任务包装器
 *
 * @author kfyty725
 * @date 2024/4/06 18:46
 * @email kfyty725@hotmail.com
 */
public class VirtualThreadTaskDecorator implements TaskDecorator {
    /**
     * 单例
     */
    public static final VirtualThreadTaskDecorator INSTANCE = new VirtualThreadTaskDecorator();

    private VirtualThreadTaskDecorator() {

    }

    @Override
    public Runnable decorate(Runnable runnable) {
        return () -> VirtualThreadExecutorHolder.getInstance().execute(runnable);
    }

    @Override
    public <V> Callable<V> decorate(Callable<V> callable) {
        return () -> CompletableFutureUtil.get(VirtualThreadExecutorHolder.getInstance().submit(callable));
    }
}
