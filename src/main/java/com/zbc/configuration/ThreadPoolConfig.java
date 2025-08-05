package com.zbc.configuration;

import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;

/**
 * 自定义线程池
 */
@Configuration
public class ThreadPoolConfig {

    /**
     * 自定义线程工厂
     */
    private final ThreadFactory threadFactory = new ThreadFactory() {
        private int count = 1;
        @Override
        public Thread newThread(@NotNull Runnable r) {
            Thread thread = new Thread(r);
            thread.setName("线程" + count);
            count++;
            return thread;
        }
    };

    /**
     * 拒绝策略(默认抛异常)
     */
    private final RejectedExecutionHandler rejectedExecutionHandler = new ThreadPoolExecutor.AbortPolicy();

    @Bean
    public ThreadPoolExecutor threadPoolExecutor() {
        return new ThreadPoolExecutor(
                3,
                5,
                100,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(4),
                threadFactory,
                rejectedExecutionHandler
        );
    }
}
