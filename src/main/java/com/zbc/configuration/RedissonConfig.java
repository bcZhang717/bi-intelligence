package com.zbc.configuration;

import lombok.Data;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "spring.redis")
@Data
public class RedissonConfig {
    /**
     * redis地址
     */
    private String host;

    /**
     * redis端口
     */
    private Integer port;

    /**
     * redis 密码
     */
    private String password;

    @Bean
    public RedissonClient redissonClient() {
        // 初始化客户端
        Config config = new Config();
        // 配置客户端(单机)
        config.useSingleServer()
                .setAddress("redis://" + host + ":" + port)
                .setPassword(password)
                .setDatabase(1);
        return Redisson.create(config);
    }

}
