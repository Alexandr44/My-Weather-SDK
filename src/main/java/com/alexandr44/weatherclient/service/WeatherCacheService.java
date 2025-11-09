package com.alexandr44.weatherclient.service;

import com.alexandr44.weatherclient.dto.WeatherResponse;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.RemovalCause;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class WeatherCacheService {

    private final Cache<String, WeatherResponse> cache;

    public WeatherCacheService() {
        this.cache = Caffeine.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .maximumSize(10)
            .removalListener((String key, WeatherResponse value, RemovalCause cause) ->
                log.info("Removed {} due to {}", key, cause)
            )
            .build();
    }

    public WeatherResponse getCached(final String city) {
        return cache.getIfPresent(city);
    }

    public void putCached(final String city, final WeatherResponse weather) {
        cache.put(city, weather);
    }

    public Set<String> getCachedCities() {
        return cache.asMap().keySet();
    }

}
