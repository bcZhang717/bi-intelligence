package com.zbc.manager;

import com.zbc.enums.ErrorCodeEnum;
import com.zbc.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;

@Component
@Slf4j
public class RedisLimiterManager {
    @Resource
    public RedissonClient redissonClient;

    /**
     * 执行限流操作
     *
     * @param key 限流标识, 比如用户 id
     */
    public void doRateLimit(String key) {
        // 创建限流器
        RRateLimiter rRateLimiter = redissonClient.getRateLimiter(key);
        // 1s 内最多访问 2 次
        rRateLimiter.trySetRate(RateType.OVERALL, 2, Duration.ofSeconds(1));
        // 每次请求消耗 1 个令牌
        boolean result = rRateLimiter.tryAcquire(1);
        if (!result) {
            throw new BusinessException(ErrorCodeEnum.TOO_MANY_REQUEST);
        }
    }

}
