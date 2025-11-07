package com.alexandr44.weatherclient.client.integration;

import com.alexandr44.weatherclient.client.WeatherClient;
import com.alexandr44.weatherclient.config.FeignConfig;
import com.alexandr44.weatherclient.config.WeatherClientConfig;
import com.alexandr44.weatherclient.dto.WeatherResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.http.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.assertNotNull;


@SpringBootTest(
    classes = {WeatherClientConfig.class, FeignConfig.class},
    properties = {
        "weather.sdk.url=https://api.openweathermap.org/data/2.5",
    }
)
@Import({FeignAutoConfiguration.class, HttpMessageConvertersAutoConfiguration.class, JacksonAutoConfiguration.class})
@EnableAutoConfiguration
public class WeatherClientIntegrationTest {

    @Autowired
    private WeatherClient weatherClient;

    @Test
    void contextLoads() {
        assertNotNull(weatherClient);
    }

    @Test
    void testWeatherRequestSuccess() {
        WeatherResponse weatherResponse = weatherClient.requestWeather("Ufa");
        System.out.println("Response: " + weatherResponse);
    }

}
