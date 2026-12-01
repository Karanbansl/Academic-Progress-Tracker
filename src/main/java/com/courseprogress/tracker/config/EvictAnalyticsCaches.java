package com.courseprogress.tracker.config;

import org.springframework.cache.annotation.CacheEvict;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@CacheEvict(cacheNames = {CacheConfig.DASHBOARD_CACHE, CacheConfig.OVERALL_PROGRESS_CACHE}, allEntries = true)
public @interface EvictAnalyticsCaches {
}
