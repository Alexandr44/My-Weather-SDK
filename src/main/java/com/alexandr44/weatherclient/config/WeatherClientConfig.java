package com.alexandr44.weatherclient.config;

import com.alexandr44.weatherclient.properties.WeatherSdkProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.alexandr44.weatherclient")
@EnableConfigurationProperties(WeatherSdkProperties.class)
public class WeatherClientConfig {
}
