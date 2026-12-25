package ru.itmo.is.lab1.orm;

import org.ehcache.Cache;
import org.ehcache.CacheManager;
import org.ehcache.config.builders.CacheConfigurationBuilder;
import org.ehcache.config.builders.CacheManagerBuilder;
import org.ehcache.config.builders.ResourcePoolsBuilder;
import org.ehcache.config.builders.ExpiryPolicyBuilder;
import org.eclipse.persistence.internal.identitymaps.CacheKey;
import java.time.Duration;
import org.ehcache.core.internal.statistics.DefaultStatisticsService;
import org.ehcache.core.statistics.CacheStatistics;

public class CacheConfiguration {
    private static final DefaultStatisticsService statisticsService = new DefaultStatisticsService();
    private static CacheManager cacheManager;

    private static CacheConfigurationBuilder<Object, EntityCacheEntry> createConfiguration() {
        return CacheConfigurationBuilder
            .newCacheConfigurationBuilder(
                Object.class,
                EntityCacheEntry.class,
                ResourcePoolsBuilder.heap(1000)
            )
            .withExpiry(
                ExpiryPolicyBuilder.timeToLiveExpiration(
                        Duration.ofSeconds(60)
                )
            );
    }

    public static CacheManager createCacheManager() {
        cacheManager = CacheManagerBuilder
            .newCacheManagerBuilder()
            .withCache("coordinates", createConfiguration())
            .withCache("location", createConfiguration())
            .withCache("route", createConfiguration())
            .using(statisticsService)
            .build(true);

        return cacheManager;
    }

    public static Cache<Object, EntityCacheEntry> getCache(String name) {
        return cacheManager.getCache(
            name,
            Object.class,
            EntityCacheEntry.class
        );
    }

    public static void close() {
        if (cacheManager != null) {
            cacheManager.close();
            cacheManager = null;
        }
    }

    public static CacheStatistics getStatistics(String name) {
        return statisticsService.getCacheStatistics(name);
    }
}
