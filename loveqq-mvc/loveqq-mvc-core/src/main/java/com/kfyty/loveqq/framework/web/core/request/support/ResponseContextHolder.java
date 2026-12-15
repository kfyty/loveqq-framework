package com.kfyty.loveqq.framework.web.core.request.support;

import com.kfyty.loveqq.framework.core.lang.ScopedLocal;
import com.kfyty.loveqq.framework.web.core.http.ServerResponse;

/**
 * 描述:
 *
 * @author kfyty725
 * @date 2021/6/18 13:32
 * @email kfyty725@hotmail.com
 */
public class ResponseContextHolder {
    static final ScopedLocal<ServerResponse> RESPONSE_LOCAL = ScopedLocal.create();

    public static ServerResponse get() {
        ServerResponse request = RESPONSE_LOCAL.get();
        if (request == null) {
            throw new IllegalStateException("The current thread is not bind to response !");
        }
        return request;
    }
}
