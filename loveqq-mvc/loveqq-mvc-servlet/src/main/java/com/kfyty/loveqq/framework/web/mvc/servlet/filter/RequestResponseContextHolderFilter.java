package com.kfyty.loveqq.framework.web.mvc.servlet.filter;

import com.kfyty.loveqq.framework.core.autoconfig.annotation.Order;
import com.kfyty.loveqq.framework.core.exception.ResolvableException;
import com.kfyty.loveqq.framework.core.lang.ConstantConfig;
import com.kfyty.loveqq.framework.web.core.http.ServerRequest;
import com.kfyty.loveqq.framework.web.core.http.ServerResponse;
import com.kfyty.loveqq.framework.web.mvc.servlet.http.ServletServerRequest;
import com.kfyty.loveqq.framework.web.mvc.servlet.http.ServletServerResponse;
import com.kfyty.loveqq.framework.web.mvc.servlet.request.support.RequestContextHolder;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static com.kfyty.loveqq.framework.core.lang.ConstantConfig.traceId;
import static com.kfyty.loveqq.framework.web.core.request.support.RequestContextHolder.REQUEST_TRACE_ID_ATTRIBUTE;

/**
 * 描述: 过滤器
 *
 * @author kfyty725
 * @date 2021/5/22 14:25
 * @email kfyty725@hotmail.com
 */
@Order(Integer.MIN_VALUE)
@WebFilter(urlPatterns = "/*")
public class RequestResponseContextHolderFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        if (request instanceof HttpServletRequest servletRequest && response instanceof HttpServletResponse servletResponse) {
            ServerRequest serverRequest = new ServletServerRequest(servletRequest);
            ServerResponse serverResponse = new ServletServerResponse(servletResponse);
            String header = serverRequest.getHeader(ConstantConfig.TRACE_ID);
            request.setAttribute(REQUEST_TRACE_ID_ATTRIBUTE, header == null || header.isEmpty() ? traceId() : header);
            RequestContextHolder.runWith(
                    serverRequest,
                    serverResponse,
                    () -> RequestContextHolder.runWithTraceId(
                            serverRequest,
                            () -> {
                                try {
                                    chain.doFilter(request, response);
                                } catch (IOException | ServletException e) {
                                    throw new ResolvableException(e);
                                }
                            })
            );
            return;
        }

        chain.doFilter(request, response);
    }
}
