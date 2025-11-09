package com.alexandr44.weatherclient.dto;

import com.alexandr44.weatherclient.enums.WeatherSdkMode;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@RequiredArgsConstructor
public class WeatherSdkProperties {

    private final String apiKey;

    private String url = "https://api.openweathermap.org/data/2.5";
    private String units = "metric";
    private String lang = "en";
    private WeatherSdkMode mode = WeatherSdkMode.ON_DEMAND;
    private long pollingTimeoutSec = 600;

}
