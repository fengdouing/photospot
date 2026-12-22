package com.photospot.service;

import com.photospot.ai.AiProperties;
import com.photospot.vo.PlanVO;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 进程内规划结果缓存（本机没有 Redis，用 ConcurrentHashMap + TTL 实现）。
 * key = 城市 + 归一化后的 query，默认 24 小时过期；
 * 同一个城市、同一类需求 24 小时内只花一次大模型的钱。
 */
@Component
public class AgentCache {

    /** 一条缓存：结果 + 过期时间戳 */
    private static final class Entry {
        final PlanVO plan;
        final long expireAt;

        Entry(PlanVO plan, long expireAt) {
            this.plan = plan;
            this.expireAt = expireAt;
        }
    }

    private final Map<String, Entry> store = new ConcurrentHashMap<>();
    private final AiProperties props;

    public AgentCache(AiProperties props) {
        this.props = props;
    }

    /** 缓存 key：城市 + 归一化 query */
    public static String key(String city, String query) {
        String c = city == null ? "" : city.trim();
        return c + "|" + normalize(query);
    }

    /** 归一化：去掉空白和标点、转小写，让「周六下午 想拍夜景」和「周六下午想拍夜景」命中同一条 */
    public static String normalize(String query) {
        if (query == null) {
            return "";
        }
        return query.trim().toLowerCase().replaceAll("[\\s,，。.、!！?？;；:：\"'“”‘’()（）\\[\\]【】]", "");
    }

    public PlanVO get(String key) {
        Entry e = store.get(key);
        if (e == null) {
            return null;
        }
        if (e.expireAt < System.currentTimeMillis()) {
            store.remove(key);
            return null;
        }
        return e.plan;
    }

    public void put(String key, PlanVO plan) {
        long ttl = Math.max(1, props.getCacheTtlMinutes()) * 60_000L;
        store.put(key, new Entry(plan, System.currentTimeMillis() + ttl));
        // 顺手清理过期项，防止 map 无限增长
        if (store.size() > 500) {
            long now = System.currentTimeMillis();
            store.entrySet().removeIf(en -> en.getValue().expireAt < now);
        }
    }

    public int size() {
        return store.size();
    }

    public void clear() {
        store.clear();
    }
}