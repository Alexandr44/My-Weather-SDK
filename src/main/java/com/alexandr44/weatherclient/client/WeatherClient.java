package com.alexandr44.weatherclient.client;

import com.alexandr44.weatherclient.dto.WeatherResponse;

public interface WeatherClient {

    WeatherResponse requestWeather(String city);

}
