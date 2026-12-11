package com.kfyty.loveqq.framework.web.core;

import com.kfyty.loveqq.framework.core.autoconfig.aware.BeanFactoryAware;
import com.kfyty.loveqq.framework.core.autoconfig.beans.BeanFactory;
import com.kfyty.loveqq.framework.core.method.MethodParameter;
import com.kfyty.loveqq.framework.core.support.AntPathMatcher;
import com.kfyty.loveqq.framework.core.support.Pair;
import com.kfyty.loveqq.framework.core.support.PatternMatcher;
import com.kfyty.loveqq.framework.core.utils.CommonUtil;
import com.kfyty.loveqq.framework.web.core.handler.ExceptionHandler;
import com.kfyty.loveqq.framework.web.core.http.ServerRequest;
import com.kfyty.loveqq.framework.web.core.http.ServerResponse;
import com.kfyty.loveqq.framework.web.core.interceptor.HandlerInterceptor;
import com.kfyty.loveqq.framework.web.core.route.Route;
import com.kfyty.loveqq.framework.web.core.route.RouteMatcher;
import com.kfyty.loveqq.framework.web.core.request.RequestMethod;
import com.kfyty.loveqq.framework.web.core.request.resolver.HandlerMethodArgumentResolver;
import com.kfyty.loveqq.framework.web.core.request.resolver.HandlerMethodReturnValueProcessor;
import com.kfyty.loveqq.framework.web.core.request.support.Model;
import com.kfyty.loveqq.framework.web.core.request.support.ModelViewContainer;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

/**
 * 描述: 基础请求分发实现
 *
 * @author kfyty725
 * @date 2024/7/7 10:53
 * @email kfyty725@hotmail.com
 */
@Data
public abstract class AbstractDispatcher<T extends AbstractDispatcher<T>> implements BeanFactoryAware {
    /**
     * log
     */
    protected static final Logger log = LoggerFactory.getLogger(AbstractDispatcher.class);

    /**
     * 视图路径前缀配置 key
     */
    protected static final String PREFIX_PARAM_NAME = "prefix";

    /**
     * 视图路径后缀配置 key
     */
    protected static final String SUFFIX_PARAM_NAME = "suffix";

    /**
     * bean 工厂
     */
    protected BeanFactory beanFactory;

    /**
     * 视图前缀
     */
    protected String prefix = CommonUtil.EMPTY_STRING;

    /**
     * 视图后缀
     */
    protected String suffix = CommonUtil.EMPTY_STRING;

    /**
     * 路径匹配器
     */
    protected PatternMatcher patternMatcher = new AntPathMatcher();

    /**
     * 请求匹配器
     */
    protected List<RouteMatcher> routeMatchers = new LinkedList<>();

    /**
     * 拦截器链
     */
    protected List<HandlerInterceptor> interceptorChains = new LinkedList<>();

    /**
     * 方法参数解析器
     */
    protected List<HandlerMethodArgumentResolver> argumentResolvers = new LinkedList<>();

    /**
     * 方法返回值处理器
     */
    protected List<HandlerMethodReturnValueProcessor> returnValueProcessors = new LinkedList<>();

    /**
     * 控制器异常处理器
     */
    protected List<ExceptionHandler> exceptionHandlers = new LinkedList<>();

    /**
     * 是否应该逐步刷新到客户端
     *
     * @param contentType 响应类型
     * @return true/false
     */
    public boolean shouldFlush(String contentType) {
        return Route.isStream(contentType);
    }

    /**
     * 匹配请求路由
     *
     * @param method  请求方法
     * @param request 请求
     * @return 路由
     */
    public Route matchRoute(RequestMethod method, ServerRequest request) {
        for (RouteMatcher routeMatcher : this.routeMatchers) {
            Route matched = routeMatcher.match(method, request);
            if (matched != null) {
                return matched;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public T addRouteMatcher(RouteMatcher routeMatcher) {
        this.routeMatchers.add(routeMatcher);
        return (T) this;
    }

    @SuppressWarnings("unchecked")
    public T addInterceptor(HandlerInterceptor interceptor) {
        this.interceptorChains.add(interceptor);
        return (T) this;
    }

    @SuppressWarnings("unchecked")
    public T addArgumentResolver(HandlerMethodArgumentResolver argumentResolver) {
        this.argumentResolvers.add(argumentResolver);
        return (T) this;
    }

    @SuppressWarnings("unchecked")
    public T addReturnProcessor(HandlerMethodReturnValueProcessor returnValueProcessor) {
        this.returnValueProcessors.add(returnValueProcessor);
        return (T) this;
    }

    @SuppressWarnings("unchecked")
    public T addExceptionHandler(ExceptionHandler exceptionHandler) {
        this.exceptionHandlers.add(exceptionHandler);
        return (T) this;
    }

    public Object resolveInternalParameter(Parameter parameter, ServerRequest request, ServerResponse response) {
        Class<?> parameterType = parameter.getType();
        if (ServerRequest.class.isAssignableFrom(parameterType)) {
            return request;
        }
        if (ServerResponse.class.isAssignableFrom(parameterType)) {
            return response;
        }
        if (parameterType.isInstance(request.getRawRequest())) {
            return request.getRawRequest();
        }
        if (parameterType.isInstance(response.getRawResponse())) {
            return response.getRawResponse();
        }
        return null;
    }

    protected Route prepareRequestResponse(Route route, ServerRequest request, ServerResponse response) {
        if (route.getProduces() != null) {
            response.setContentType(route.getProduces());
        }
        if (route.isStream()) {
            response.setHeader("Connection", "keep-alive");
            response.setHeader("Transfer-Encoding", "chunked");
        }
        if (route.isEventStream()) {
            response.setHeader("Connection", "keep-alive");
            response.setHeader("Cache-Control", "no-cache");
        }
        if (log.isDebugEnabled()) {
            log.debug("Matched route uri [{}] to request URI [{}] !", route.getUri(), request.getRequestURI());
        }
        return route;
    }

    protected List<HandlerInterceptor> collectAppliedInterceptor(ServerRequest request, ServerResponse response) {
        return this.interceptorChains.stream().filter(e -> this.shouldApplyInterceptor(request, response, e)).toList();
    }

    protected boolean applyPreInterceptor(ServerRequest request, ServerResponse response, Route handler, List<HandlerInterceptor> interceptorChains) {
        for (HandlerInterceptor interceptor : interceptorChains) {
            if (!interceptor.preHandle(request, response, handler)) {
                return false;
            }
        }
        return true;
    }

    protected Object applyPostInterceptor(ServerRequest request, ServerResponse response, Route handler, Object value, List<HandlerInterceptor> interceptorChains) {
        for (HandlerInterceptor interceptor : this.interceptorChains) {
            value = interceptor.postHandle(request, response, handler, value);
        }
        return value;
    }

    protected void applyCompletionInterceptor(ServerRequest request, ServerResponse response, Route handler, Throwable e, List<HandlerInterceptor> interceptorChains) {
        for (HandlerInterceptor interceptor : this.interceptorChains) {
            interceptor.afterCompletion(request, response, handler, e);
        }
    }

    protected Pair<MethodParameter, Object> obtainExceptionHandleValue(ServerRequest request, ServerResponse response, Route route, Throwable throwable) throws Throwable {
        for (ExceptionHandler exceptionHandler : this.exceptionHandlers) {
            if (exceptionHandler.canHandle(route, throwable)) {
                return exceptionHandler.handle(request, response, route, throwable);
            }
        }
        throw throwable;
    }

    protected Object handleReturnValue(Object retValue, MethodParameter returnType, ServerRequest request, ServerResponse response) throws Exception {
        ModelViewContainer container = new ModelViewContainer(this.prefix, this.suffix, request, response);
        if (returnType != null) {
            Arrays.stream(returnType.getMethodArgs()).filter(e -> e != null && Model.class.isAssignableFrom(e.getClass())).findFirst().ifPresent(e -> container.setModel((Model) e));
        }
        for (HandlerMethodReturnValueProcessor returnValueProcessor : this.returnValueProcessors) {
            if (returnValueProcessor.supportsReturnType(retValue, returnType)) {
                return this.applyHandleReturnValueProcessor(retValue, returnType, container, returnValueProcessor);
            }
        }
        throw new IllegalArgumentException("The return value and Content-Type doesn't support yet, please configure a HandlerMethodReturnValueProcessor to handle return value.");
    }

    /**
     * 应用返回值处理器
     *
     * @param retValue             处理器返回值
     * @param returnType           返回值类型
     * @param container            模型视图容器
     * @param returnValueProcessor 返回值处理器
     * @return 可能的处理后的返回值，servlet 会直接写入响应，无返回值。reactor-netty 会适配返回值，返回适配后的返回值
     */
    protected Object applyHandleReturnValueProcessor(Object retValue, MethodParameter returnType, ModelViewContainer container, HandlerMethodReturnValueProcessor returnValueProcessor) throws Exception {
        returnValueProcessor.handleReturnValue(retValue, returnType, container);
        return null;
    }

    /**
     * 判断是否可以应用拦截器
     *
     * @param request     请求
     * @param response    响应
     * @param interceptor 拦截器
     * @return true or false
     */
    protected boolean shouldApplyInterceptor(ServerRequest request, ServerResponse response, HandlerInterceptor interceptor) {
        final String requestURI = request.getRequestURI();
        if (interceptor.excludes() != null) {
            for (String exclude : interceptor.excludes()) {
                if (this.patternMatcher.matches(exclude, requestURI)) {
                    return false;
                }
            }
        }
        if (interceptor.includes() != null) {
            for (String include : interceptor.includes()) {
                if (this.patternMatcher.matches(include, requestURI)) {
                    return true;
                }
            }
            return false;                                                   // 配置了包含规则，但是没有匹配的，不可以应用
        }
        return true;
    }
}
