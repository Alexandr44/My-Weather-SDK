package com.alexandr44.weatherclient.client;

import com.alexandr44.weatherclient.dto.OpenWeatherResponse;
import com.alexandr44.weatherclient.dto.WeatherResponse;
import com.alexandr44.weatherclient.mapper.WeatherResponseMapper;
import com.alexandr44.weatherclient.openweather.OpenWeatherClient;
import com.alexandr44.weatherclient.properties.WeatherSdkProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WeatherClientImpl implements WeatherClient {

    private final WeatherSdkProperties weatherSdkProperties;
    private final OpenWeatherClient openWeatherClient;
    private final WeatherResponseMapper weatherResponseMapper;

    @Override
    public WeatherResponse requestWeather(String city) {

        final ResponseEntity<OpenWeatherResponse> responseResponseEntity;
        try {
            responseResponseEntity = openWeatherClient.getWeatherByCity(
                city,
                weatherSdkProperties.getApiKey(),
                weatherSdkProperties.getUnits(),
                weatherSdkProperties.getLang()
            );
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException(ex);
        }

        return weatherResponseMapper.toWeatherResponse(responseResponseEntity.getBody());
    }

}
