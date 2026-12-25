package ru.itmo.is.lab1.orm;

import org.eclipse.persistence.internal.identitymaps.CacheKey;

public record EntityCacheEntry(
        CacheKey cacheKey,
        Object entity
) {}