package com.alexandr44.weatherclient.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "com.alexandr44.weatherclient.openweather")
public class FeignConfig {

}
