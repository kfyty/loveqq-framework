package com.kfyty.loveqq.framework.boot.autoconfig.support;

import com.kfyty.loveqq.framework.core.autoconfig.DestroyBean;
import com.kfyty.loveqq.framework.core.autoconfig.InitializingBean;
import com.kfyty.loveqq.framework.core.autoconfig.aware.PropertyContextAware;
import com.kfyty.loveqq.framework.core.autoconfig.beans.BeanDefinition;
import com.kfyty.loveqq.framework.core.autoconfig.beans.BeanFactory;
import com.kfyty.loveqq.framework.core.autoconfig.env.GenericPropertiesContext;
import com.kfyty.loveqq.framework.core.autoconfig.scope.ScopeProxyFactory;
import com.kfyty.loveqq.framework.core.autoconfig.scope.ScopeRefreshed;
import com.kfyty.loveqq.framework.core.proxy.MethodProxy;
import com.kfyty.loveqq.framework.core.utils.IOC;
import com.kfyty.loveqq.framework.core.utils.ReflectUtil;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import static com.kfyty.loveqq.framework.core.autoconfig.beans.BeanDefinition.SCOPE_PROTOTYPE;

/**
 * 描述: 原型代理工厂
 *
 * @author kfyty725
 * @date 2022/10/22 10:17
 * @email kfyty725@hotmail.com
 */
public class PrototypeScopeProxyFactory implements ScopeProxyFactory, InitializingBean, PropertyContextAware {
    /**
     * 结构化原型本地变量
     */
    private static final ThreadLocal<Deque<StructPrototype>> STRUCT_PROTOTYPE_LOCAL = ThreadLocal.withInitial(LinkedList::new);

    /**
     * bean 缓存，仅存储实现了 {@link ScopeRefreshed} 接口的 bean
     */
    protected final Map<String, Object> cache = new ConcurrentHashMap<>();

    /**
     * 配置上下文
     */
    protected GenericPropertiesContext propertiesContext;

    @Override
    public void setPropertyContext(GenericPropertiesContext propertiesContext) {
        this.propertiesContext = propertiesContext;
    }

    @Override
    public void afterPropertiesSet() {
        StructPrototype.factory = this;
    }

    @Override
    public Object getObject(BeanDefinition beanDefinition, BeanFactory beanFactory) {
        String beanName = beanDefinition.getBeanName();
        Object bean = this.getStructPrototypeBean(beanName);
        if (bean != null) {
            return bean;
        }
        if (ScopeRefreshed.class.isAssignableFrom(beanDefinition.getBeanType())) {
            return this.cache.computeIfAbsent(beanName, key -> beanFactory.registerBean(beanDefinition));
        }
        return beanFactory.registerBean(beanDefinition);
    }

    /**
     * 基于代理的原型作用域为方法级别，执行完毕后就要销毁 bean
     *
     * @param beanDefinition bean 定义
     * @param beanFactory    bean 工厂
     * @param bean           目标 bean
     * @param methodProxy    执行的代理方法
     */
    @Override
    public void onInvoked(BeanDefinition beanDefinition, BeanFactory beanFactory, Object bean, MethodProxy methodProxy) {
        // 结构化作用域里存在，则由结构化作用域本身进行销毁
        if (this.getStructPrototypeBean(beanDefinition.getBeanName()) == bean) {
            return;
        }

        // 获取执行的目标方法
        final Method method = methodProxy.getTargetMethod();

        // 如果已经是销毁方法，则不再执行，避免销毁多次
        if (Objects.equals(beanDefinition.getDestroyMethod(bean), method)) {
            return;
        }

        // 如果已经是销毁方法，则不再执行，避免销毁多次
        if (bean instanceof DestroyBean) {
            Method destroy = ReflectUtil.getMethod(DestroyBean.class, "destroy");
            if (ReflectUtil.isSuperMethod(destroy, method)) {
                return;
            }
        }

        if (bean instanceof ScopeRefreshed scopeRefreshed) {
            scopeRefreshed.onRefreshed(this.propertiesContext);
        } else {
            beanFactory.destroyBean(beanDefinition.getBeanName(), bean);
        }
    }

    /**
     * 从结构化作用域里尝试获取 bean
     *
     * @param beanName bean name
     * @return bean
     */
    private Object getStructPrototypeBean(String beanName) {
        Deque<StructPrototype> structPrototypes = STRUCT_PROTOTYPE_LOCAL.get();
        for (StructPrototype structPrototype : structPrototypes) {
            Object bean = structPrototype.getBean(beanName);
            if (bean != null) {
                return bean;
            }
        }
        return null;
    }

    public static StructPrototype open(Class<?>... classes) {
        return new StructPrototype(classes.length).open(classes);
    }

    public static StructPrototype open(String... names) {
        return new StructPrototype(names.length).open(names);
    }

    private static class StructPrototype implements AutoCloseable {
        /**
         * 原型工厂
         */
        private static PrototypeScopeProxyFactory factory;

        /**
         * 本次开启的 bean
         */
        private final Object[][] beans;

        private StructPrototype(int length) {
            this.beans = new Object[2][length];
        }

        public Object getBean(String beanName) {
            for (int i = 0; i < this.beans[0].length; i++) {
                if (this.beans[0][i].equals(beanName)) {
                    return this.beans[1][i];
                }
            }
            return null;
        }

        public StructPrototype open(Class<?>... classes) {
            String[] names = new String[classes.length];
            loop:
            for (int i = 0; i < classes.length; i++) {
                Map<String, BeanDefinition> beanDefinitions = IOC.getBeanFactory().getBeanDefinitions(classes[i], false);
                for (BeanDefinition value : beanDefinitions.values()) {
                    if (value.getBeanType() == classes[i] && SCOPE_PROTOTYPE.equals(value.getScope())) {
                        names[i] = value.getBeanName();
                        continue loop;
                    }
                }
                throw new IllegalArgumentException("The bean definition doesn't exists of type: " + classes[i]);
            }
            return open(names);
        }

        public StructPrototype open(String... names) {
            for (int i = 0; i < names.length; i++) {
                String name = names[i];
                Object bean = factory.cache.get(name);
                if (bean == null) {
                    bean = IOC.getBean(name);
                    if (bean instanceof ScopeRefreshed) {
                        Object exists = factory.cache.putIfAbsent(name, bean);
                        if (exists != null) {
                            bean = exists;                                                                              // 其他线程可能已创建，使用已缓存的
                        }
                    }
                }
                this.beans[0][i] = name;
                this.beans[1][i] = bean;
            }
            STRUCT_PROTOTYPE_LOCAL.get().push(this);
            return this;
        }

        @Override
        public String toString() {
            return Arrays.toString(this.beans[0]);
        }

        @Override
        public void close() {
            try {
                for (int i = 0; i < this.beans[0].length; i++) {
                    Object bean = this.beans[1][i];
                    if (bean instanceof ScopeRefreshed scopeRefreshed) {
                        scopeRefreshed.onRefreshed(factory.propertiesContext);
                    } else {
                        IOC.getBeanFactory().destroyBean((String) this.beans[0][i], bean);
                    }
                }
            } finally {
                StructPrototype popped = STRUCT_PROTOTYPE_LOCAL.get().pop();
                if (popped != this) {
                    throw new IllegalStateException("Struct prototype pop state error.");
                }
            }
        }
    }
}
