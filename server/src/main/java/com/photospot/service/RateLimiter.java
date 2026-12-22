package com.photospot.service;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 进程内日限流：每个用户每天最多 N 次规划（默认 20 次），第二天自动重置。
 * 单实例够用；以后上多实例把这里换成 Redis INCR + EXPIRE 即可，接口不变。
 */
@Component
public class RateLimiter {

    /** 一个用户当天的计数器 */
    private static final class Counter {
        final LocalDate day;
        final AtomicInteger count = new AtomicInteger(0);

        Counter(LocalDate day) {
            this.day = day;
        }
    }

    private final Map<Long, Counter> store = new ConcurrentHashMap<>();

    /** 尝试消耗一次额度：false 表示今天已经超限 */
    public boolean tryAcquire(Long userId, int dailyLimit) {
        LocalDate today = LocalDate.now();
        Counter c = store.compute(userId, (k, old) ->
                (old == null || !old.day.equals(today)) ? new Counter(today) : old);
        return c.count.incrementAndGet() <= dailyLimit;
    }

    /** 今天已经用了几次 */
    public int usedToday(Long userId) {
        Counter c = store.get(userId);
        if (c == null || !c.day.equals(LocalDate.now())) {
            return 0;
        }
        return c.count.get();
    }

    public void clear() {
        store.clear();
    }
}