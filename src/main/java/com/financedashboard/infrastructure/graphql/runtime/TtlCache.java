package com.financedashboard.infrastructure.graphql.runtime;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class TtlCache<K, V> {
    private final Duration ttl;
    private final Map<K, CacheEntry<V>> entries = new ConcurrentHashMap<>();

    public TtlCache(Duration ttl) {
        this.ttl = ttl;
    }

    public V get(K key, Supplier<V> supplier) {
        CacheEntry<V> existing = entries.get(key);
        if (existing != null && existing.expiresAt().isAfter(Instant.now())) {
            return existing.value();
        }
        V value = supplier.get();
        entries.put(key, new CacheEntry<>(value, Instant.now().plus(ttl)));
        return value;
    }

    public void invalidateAll() {
        entries.clear();
    }

    private record CacheEntry<V>(V value, Instant expiresAt) {
    }
}
