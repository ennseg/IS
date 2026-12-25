package ru.itmo.is.lab1.orm;

import org.ehcache.Cache;
import org.eclipse.persistence.descriptors.ClassDescriptor;
import org.eclipse.persistence.internal.identitymaps.CacheKey;
import org.eclipse.persistence.internal.identitymaps.WeakIdentityMap;
import org.eclipse.persistence.internal.sessions.AbstractSession;
import java.util.Locale;

public class EhcacheIdentityMap extends WeakIdentityMap {

    private final Cache<Object, EntityCacheEntry> cache;

    public EhcacheIdentityMap(int size, ClassDescriptor descriptor, AbstractSession session, boolean isIsolated) {
        super(size, descriptor, session, isIsolated);

        if (session.isServerSession()) {
            String cacheName = descriptor
                .getJavaClass()
                .getSimpleName()
                .toLowerCase(Locale.ROOT);

            cache = CacheConfiguration.getCache(cacheName);
        } else {
            cache = null;
        }
    }

    @Override
    public CacheKey getCacheKey(Object id, boolean forMerge) {

        if (cache == null || forMerge) {
            return super.getCacheKey(id, forMerge);
        }

        EntityCacheEntry entry = cache.get(id);
        CacheKey currentKey = super.getCacheKey(id, false);

        if (entry != null) {
            if (entry.cacheKey() == currentKey && currentKey != null && entry.entity() == currentKey.getObject()) {
                return entry.cacheKey();
            }

            cache.remove(id, entry);
        }

        if (currentKey != null) {

            Object entity = currentKey.getObject();

            if (entity != null) {
                cache.put(id, new EntityCacheEntry(currentKey, entity));
            }
        }

        return currentKey;
    }

    @Override
    public Object remove(CacheKey cacheKey) {

        Object result = super.remove(cacheKey);

        if (cache != null && cacheKey != null) {
            cache.remove(cacheKey.getKey());
        }

        return result;
    }
}