package com.thy.flight.config;

import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RedisConfigTest {

    private final RedisConfig redisConfig = new RedisConfig();

    @Test
    void errorHandler_isNotNull() {
        CacheErrorHandler handler = redisConfig.errorHandler();
        assertThatNoException().isThrownBy(() -> {
            assert handler != null;
        });
    }

    @Test
    void errorHandler_handleCacheGetError_doesNotThrow() {
        CacheErrorHandler handler = redisConfig.errorHandler();
        Cache cache = mock(Cache.class);
        when(cache.getName()).thenReturn("testCache");

        assertThatNoException().isThrownBy(() ->
                handler.handleCacheGetError(new RuntimeException("redis down"), cache, "key1"));
    }

    @Test
    void errorHandler_handleCachePutError_doesNotThrow() {
        CacheErrorHandler handler = redisConfig.errorHandler();
        Cache cache = mock(Cache.class);
        when(cache.getName()).thenReturn("testCache");

        assertThatNoException().isThrownBy(() ->
                handler.handleCachePutError(new RuntimeException("redis down"), cache, "key1", "value1"));
    }

    @Test
    void errorHandler_handleCacheEvictError_doesNotThrow() {
        CacheErrorHandler handler = redisConfig.errorHandler();
        Cache cache = mock(Cache.class);
        when(cache.getName()).thenReturn("testCache");

        assertThatNoException().isThrownBy(() ->
                handler.handleCacheEvictError(new RuntimeException("redis down"), cache, "key1"));
    }

    @Test
    void errorHandler_handleCacheClearError_doesNotThrow() {
        CacheErrorHandler handler = redisConfig.errorHandler();
        Cache cache = mock(Cache.class);
        when(cache.getName()).thenReturn("testCache");

        assertThatNoException().isThrownBy(() ->
                handler.handleCacheClearError(new RuntimeException("redis down"), cache));
    }
}
