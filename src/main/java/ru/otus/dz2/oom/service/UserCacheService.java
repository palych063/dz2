package ru.otus.dz2.oom.service;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class UserCacheService {

    private final Map<String, Object> cache = new HashMap<>();

    public void putInCache(String key, Object value) {
        cache.put(key, value);
    }

    public Object getFromCache(String key) {
        return cache.get(key);
    }

    public void addToMemoryLeak() {
        for (int i = 0; i < 1000; i++) {
            String largeString = UUID.randomUUID().toString().repeat(100);
            cache.put(UUID.randomUUID().toString(), largeString);
        }
    }

    public int getCacheSize() {
        return cache.size();
    }
}