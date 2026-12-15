package com.kfyty.loveqq.framework.core.lang.function;

/**
 * 描述:
 *
 * @author kfyty725
 * @date 2026/12/15 11:37
 * @email kfyty725@hotmail.com
 */
@FunctionalInterface
public interface ThrowableRunnable {
    /**
     * 运行任务
     */
    void run() throws Throwable;
}
