package com.alexandr44.weatherclient.client;

import com.alexandr44.weatherclient.dto.OpenWeatherResponse;
import com.alexandr44.weatherclient.dto.WeatherResponse;
import com.alexandr44.weatherclient.exception.WeatherException;
import com.alexandr44.weatherclient.mapper.WeatherResponseMapper;
import com.alexandr44.weatherclient.openweather.OpenWeatherClient;
import com.alexandr44.weatherclient.properties.WeatherSdkProperties;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherClientImpl implements WeatherClient {

    private final WeatherSdkProperties weatherSdkProperties;
    private final OpenWeatherClient openWeatherClient;
    private final WeatherResponseMapper weatherResponseMapper;

    @Override
    public WeatherResponse requestWeather(String city) throws WeatherException {

        final ResponseEntity<OpenWeatherResponse> responseResponseEntity;
        try {
            responseResponseEntity = openWeatherClient.getWeatherByCity(
                city,
                weatherSdkProperties.getApiKey(),
                weatherSdkProperties.getUnits(),
                weatherSdkProperties.getLang()
            );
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

        return weatherResponseMapper.toWeatherResponse(responseResponseEntity.getBody());
    }

}
