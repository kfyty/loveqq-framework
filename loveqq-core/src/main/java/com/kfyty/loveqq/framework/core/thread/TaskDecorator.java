package com.kfyty.loveqq.framework.core.thread;

import java.util.concurrent.Callable;

/**
 * 描述: 任务装饰器
 *
 * @author kfyty725
 * @date 2026/12/14 11:01
 * @email kfyty725@hotmail.com
 */
public interface TaskDecorator {
    /**
     * 装饰任务
     *
     * @param task 任务
     * @return 任务
     */
    Runnable decorate(Runnable task);

    /**
     * 装饰有返回值的任务
     *
     * @param call 任务
     * @return 任务
     */
    <V> Callable<V> decorate(Callable<V> call);
}
