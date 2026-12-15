package com.kfyty.core;

import com.kfyty.loveqq.framework.core.lang.ScopedLocal;
import com.kfyty.loveqq.framework.core.lang.ScopedValueScopedLocal;
import com.kfyty.loveqq.framework.core.lang.ThreadLocalScopedLocal;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * 描述:
 *
 * @author kfyty725
 * @date 2026/12/15 10:41
 * @email kfyty725@hotmail.com
 */
@Slf4j
public class ScopedLocalTest {

    @Test
    public void threadLocalTest() {
        ScopedLocal<String> local = new ThreadLocalScopedLocal<>();
        local.runWith("1", () -> {
            Assertions.assertEquals("1", local.get());
            local.runWith("2", () -> Assertions.assertEquals("2", local.get()));
            Assertions.assertEquals("1", local.get());
        });
        Assertions.assertNull(local.get());
    }

    @Test
    public void scopedValueTest() {
        ScopedLocal<String> local = new ScopedValueScopedLocal<>();
        local.runWith("1", () -> {
            Assertions.assertEquals("1", local.get());
            local.runWith("2", () -> Assertions.assertEquals("2", local.get()));
            Assertions.assertEquals("1", local.get());
        });
        Assertions.assertNull(local.get());
    }
}
