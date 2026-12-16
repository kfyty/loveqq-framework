package com.kfyty.loveqq.framework.boot.test.scope;

import com.kfyty.loveqq.framework.boot.K;
import com.kfyty.loveqq.framework.boot.autoconfig.support.PrototypeScopeProxyFactory;
import com.kfyty.loveqq.framework.core.autoconfig.CommandLineRunner;
import com.kfyty.loveqq.framework.core.autoconfig.annotation.Autowired;
import com.kfyty.loveqq.framework.core.autoconfig.annotation.BootApplication;
import com.kfyty.loveqq.framework.core.autoconfig.annotation.Component;
import com.kfyty.loveqq.framework.core.autoconfig.annotation.PrototypeScope;
import lombok.Getter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * 描述:
 *
 * @author kfyty725
 * @date 2026/12/16 11:37
 * @email kfyty725@hotmail.com
 */
@BootApplication
public class StructScopeTest implements CommandLineRunner {
    @Autowired
    private User user;

    @Autowired
    private Dog dog;

    @Getter
    @Component
    @PrototypeScope
    static class User {
        private final long time = System.currentTimeMillis();
    }

    @Getter
    @Component
    @PrototypeScope
    static class Dog {
        private final long time = System.currentTimeMillis();
    }

    @Test
    public void test() {
        K.run(StructScopeTest.class);
    }

    @Override
    public void run(String... args) throws Exception {
        Assertions.assertNotEquals(user.getTime(), user.getTime());

        try (AutoCloseable closeable = PrototypeScopeProxyFactory.open(User.class, Dog.class)) {
            long userTime1 = user.getTime();
            long dogTime1 = dog.getTime();
            Assertions.assertEquals(userTime1, user.getTime());
            Assertions.assertEquals(dogTime1, dog.getTime());
            try (AutoCloseable close = PrototypeScopeProxyFactory.open(User.class)) {
                Assertions.assertNotEquals(userTime1, user.getTime());
                Assertions.assertEquals(dogTime1, dog.getTime());
            }
            Assertions.assertEquals(userTime1, user.getTime());
        }
    }
}
