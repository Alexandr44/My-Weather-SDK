package com.alexandr44.weatherclient.service;

import com.alexandr44.weatherclient.dto.WeatherResponse;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class WeatherCacheService {

    private final Cache<String, WeatherResponse> cache;

    public WeatherCacheService() {
        this.cache = Caffeine.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .maximumSize(10)
            .build();
    }

    public WeatherResponse getCached(String city) {
        return cache.getIfPresent(city.toLowerCase());
    }

    public void putCached(String city, WeatherResponse weather) {
        cache.put(city.toLowerCase(), weather);
    }

}
