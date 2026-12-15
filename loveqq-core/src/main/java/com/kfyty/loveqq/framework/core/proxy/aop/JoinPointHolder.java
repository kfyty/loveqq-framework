package com.kfyty.loveqq.framework.core.proxy.aop;

import com.kfyty.loveqq.framework.core.lang.ScopedLocal;
import org.aspectj.lang.JoinPoint;

/**
 * 描述: 暴露 MethodInvocationProceedingJoinPoint
 *
 * @author kfyty725
 * @date 2021/8/1 14:33
 * @email kfyty725@hotmail.com
 */
public abstract class JoinPointHolder {
    public static final ScopedLocal<JoinPoint> CURRENT_JOIN_POINT = ScopedLocal.create();

    /**
     * 获取 {@link JoinPoint}
     *
     * @return {@link JoinPoint}
     */
    public static JoinPoint currentJoinPoint() throws IllegalStateException {
        JoinPoint joinPoint = CURRENT_JOIN_POINT.get();
        if (joinPoint == null) {
            throw new IllegalStateException("The join point doesn't exists on this thread !");
        }
        return joinPoint;
    }
}
