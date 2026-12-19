package com.kfyty.loveqq.framework.boot.data.jdbc;

import com.kfyty.loveqq.framework.core.lang.ScopedLocal;
import com.kfyty.loveqq.framework.core.lang.function.ThrowableSupplier;
import lombok.NoArgsConstructor;

import javax.sql.DataSource;
import java.util.Collections;
import java.util.Map;

/**
 * 描述: {@link ThreadLocal} 实现
 *
 * @author kfyty725
 * @date 2022/5/30 14:55
 * @email kfyty725@hotmail.com
 */
@NoArgsConstructor
public class ScopedLocalRoutingDataSource extends AbstractRoutingDataSource {
    /**
     * 线程上下文数据源 key
     */
    public static final ScopedLocal<Object> DATA_SOURCE_KEY = ScopedLocal.create();

    public ScopedLocalRoutingDataSource(DataSource defaultDataSource) {
        this(defaultDataSource, Collections.emptyMap());
    }

    public ScopedLocalRoutingDataSource(DataSource defaultDataSource, Map<Object, DataSource> dataSourceMap) {
        this.setDefaultDataSource(defaultDataSource);
        this.addDataSource(dataSourceMap);
    }

    @Override
    protected Object obtainTargetDataSourceKey() {
        return DATA_SOURCE_KEY.get();
    }

    /**
     * 在指定的数据源上执行
     *
     * @param dataSourceKey 数据源 key
     * @param supplier      结果提供者
     * @return 返回数据
     */
    public static <T> T proceedOnDataSource(Object dataSourceKey, ThrowableSupplier<T> supplier) throws Throwable {
        return DATA_SOURCE_KEY.callWith(dataSourceKey, supplier);
    }
}
