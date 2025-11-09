package com.alexandr44.weatherclient.client;

import com.alexandr44.weatherclient.dto.WeatherSdkProperties;
import com.alexandr44.weatherclient.mapper.WeatherResponseMapper;
import com.alexandr44.weatherclient.openweather.OpenWeatherClient;
import com.alexandr44.weatherclient.service.WeatherCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class WeatherClientFactory {

    private final OpenWeatherClient openWeatherClient;
    private final WeatherResponseMapper weatherResponseMapper;

    private final Map<String, WeatherClient> clientMap = new ConcurrentHashMap<>();

    public WeatherClient create(final WeatherSdkProperties properties) {
        return clientMap.computeIfAbsent(properties.getApiKey(), (key) -> new WeatherClientImpl(
            openWeatherClient,
            new WeatherCacheService(),
            weatherResponseMapper,
            properties
        ));
    }

    public void shutdownAll() {
        clientMap.forEach((s, weatherClient) -> weatherClient.shutdown());
        clientMap.clear();
    }

    public void shutdown(final String apiKey) {
        final WeatherClient weatherClient = clientMap.get(apiKey);
        if (weatherClient != null) {
            weatherClient.shutdown();
            clientMap.remove(apiKey);
        }
    }

}
