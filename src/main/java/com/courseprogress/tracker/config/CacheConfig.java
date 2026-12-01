package com.courseprogress.tracker.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {

    public static final String DASHBOARD_CACHE = "dashboardSummary";
    public static final String OVERALL_PROGRESS_CACHE = "overallProgress";
}
