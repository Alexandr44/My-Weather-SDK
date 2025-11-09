package com.alexandr44.weatherclient.client;

import com.alexandr44.weatherclient.dto.OpenWeatherResponse;
import com.alexandr44.weatherclient.dto.WeatherResponse;
import com.alexandr44.weatherclient.dto.WeatherSdkProperties;
import com.alexandr44.weatherclient.enums.WeatherSdkMode;
import com.alexandr44.weatherclient.exception.WeatherException;
import com.alexandr44.weatherclient.mapper.WeatherResponseMapper;
import com.alexandr44.weatherclient.openweather.OpenWeatherClient;
import com.alexandr44.weatherclient.service.WeatherCacheService;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
class WeatherClientImpl implements WeatherClient {

    private final OpenWeatherClient openWeatherClient;
    private final WeatherCacheService weatherCacheService;
    private final WeatherResponseMapper weatherResponseMapper;
    private final WeatherSdkProperties weatherSdkProperties;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final ConcurrentMap<String, Object> cityLocks = new ConcurrentHashMap<>();
    private final AtomicBoolean deleted = new AtomicBoolean(false);


    public WeatherClientImpl(OpenWeatherClient openWeatherClient, WeatherCacheService weatherCacheService, WeatherResponseMapper weatherResponseMapper, WeatherSdkProperties weatherSdkProperties) {
        this.openWeatherClient = openWeatherClient;
        this.weatherCacheService = weatherCacheService;
        this.weatherResponseMapper = weatherResponseMapper;
        this.weatherSdkProperties = weatherSdkProperties;
        init();
    }

    @Override
    public WeatherResponse requestWeather(final String cityInput) throws WeatherException {
        checkDeleted();
        final String city = cityInput.toLowerCase();

        final Object cityLock = cityLocks.computeIfAbsent(city, c -> new Object());
        synchronized (cityLock) {
            try {
                final WeatherResponse weatherCachedResponse = weatherCacheService.getCached(city);
                if (weatherCachedResponse != null) {
                    return weatherCachedResponse;
                }

                final OpenWeatherResponse openWeatherResponse = callWeatherApi(city);
                final WeatherResponse weatherResponse = weatherResponseMapper.toWeatherResponse(openWeatherResponse);
                weatherCacheService.putCached(city, weatherResponse);
                return weatherResponse;
            } finally {
                cityLocks.remove(city);
            }
        }
    }

    @Override
    public void shutdown() {
        scheduler.shutdownNow();
        deleted.set(true);
    }

    private void init() {
        if (weatherSdkProperties.getMode() == WeatherSdkMode.POLLING) {
            startPolling();
        }
    }

    private void checkDeleted() throws WeatherException {
        if (deleted.get()) {
            throw new WeatherException("This WeatherClient instance has been deleted.");
        }
    }

    private OpenWeatherResponse callWeatherApi(final String city) throws WeatherException {
        try {
            log.info("Executing request to Weather API for city: {}", city);
            return openWeatherClient.getWeatherByCity(
                city,
                weatherSdkProperties.getApiKey(),
                weatherSdkProperties.getUnits(),
                weatherSdkProperties.getLang()
            ).getBody();
        } catch (FeignException ex) {
            final String msg = String.format(
                "Failed while requesting weather for city '%s', got response status %s and reason %s",
                city, ex.status(), ex.getMessage());
            log.warn(msg, ex);
            throw new WeatherException(msg);
        } catch (Exception ex) {
            final String msg = String.format("Got exception while requesting weather for city '%s'", city);
            log.warn(msg, ex);
            throw new WeatherException(msg);
        }
    }

    private void startPolling() {
        scheduler.scheduleAtFixedRate(() ->
            weatherCacheService.getCachedCities().forEach(city -> {
                try {
                    final OpenWeatherResponse openWeatherResponse = callWeatherApi(city);
                    final WeatherResponse weatherResponse = weatherResponseMapper.toWeatherResponse(openWeatherResponse);
                    weatherCacheService.putCached(city, weatherResponse);
                } catch (Exception e) {
                    log.error("Failed to update city {}: reason {}", city, e.getMessage());
                }
            }), 0, weatherSdkProperties.getPollingTimeoutSec(), TimeUnit.SECONDS);
    }

}
