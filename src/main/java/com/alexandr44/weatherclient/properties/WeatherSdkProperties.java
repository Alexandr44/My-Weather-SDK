package com.alexandr44.weatherclient.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "weather.sdk")
public class WeatherSdkProperties {

    private String url = "https://api.openweathermap.org/data/2.5";
    private String units = "metric";
    private String lang = "en";
    private String apiKey;

}
