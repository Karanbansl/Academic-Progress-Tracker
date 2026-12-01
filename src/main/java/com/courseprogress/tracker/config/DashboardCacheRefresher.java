package com.courseprogress.tracker.config;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * The dashboard summary contains time-dependent data (overdue vs. upcoming tasks,
 * today's streak, the current week's goal and the 7-day chart). Mutations already
 * evict the cache, but when nothing changes the cached copy would never expire.
 * This periodically evicts it so time-based values stay current.
 */
@Component
@EnableScheduling
public class DashboardCacheRefresher {

    @Scheduled(
            fixedRateString = "${app.cache.dashboard-refresh-ms:60000}",
            initialDelayString = "${app.cache.dashboard-refresh-ms:60000}"
    )
    @CacheEvict(cacheNames = CacheConfig.DASHBOARD_CACHE, allEntries = true)
    public void evictDashboardCache() {
        // Eviction is performed by @CacheEvict.
    }
}
