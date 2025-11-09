package com.alexandr44.weatherclient.client;

import com.alexandr44.weatherclient.dto.WeatherResponse;
import com.alexandr44.weatherclient.exception.WeatherException;

public interface WeatherClient {

    WeatherResponse requestWeather(final String cityInput) throws WeatherException;

    void shutdown();

}
