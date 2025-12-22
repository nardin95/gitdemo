package com.branchapp.gitdemo.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class CacheConfig {

    public static final String USER_AGG_CACHE = "userAggregate";

    @Bean
    public CacheManager cacheManager(
            @Value("${github.cache.ttl:5m}") Duration ttl,
            @Value("${github.cache.max-size:1000}") long maxSize
    ) {
        CaffeineCacheManager cm = new CaffeineCacheManager(USER_AGG_CACHE);
        cm.setCaffeine(Caffeine.newBuilder()
                .maximumSize(maxSize)
                .expireAfterWrite(ttl)
        );
        return cm;
    }
}

