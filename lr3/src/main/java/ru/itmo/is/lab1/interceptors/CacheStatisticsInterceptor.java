package ru.itmo.is.lab1.interceptors;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import org.ehcache.core.statistics.CacheStatistics;
import ru.itmo.is.lab1.orm.CacheConfiguration;

import java.util.logging.Logger;

@Interceptor
@LogCacheStatistics
@Priority(Interceptor.Priority.APPLICATION)
public class CacheStatisticsInterceptor {

    private static final Logger logger = Logger.getLogger(CacheStatisticsInterceptor.class.getName());

    @Inject
    CacheLoggingSettings settings;

    @AroundInvoke
    public Object intercept(InvocationContext context)
            throws Exception {

        Object result = context.proceed();

        if (settings.isEnabled()) {
            logger.info("Method: " + context.getMethod().getName());

            printStatistics("coordinates");
            printStatistics("location");
            printStatistics("route");
        }

        return result;
    }

    private void printStatistics(String cacheName) {
        CacheStatistics statistics = CacheConfiguration.getStatistics(cacheName);

        logger.info(
        "Cache: " + cacheName + " | Hits: " + statistics.getCacheHits() + " | Misses: " + statistics.getCacheMisses()
        );
    }
}