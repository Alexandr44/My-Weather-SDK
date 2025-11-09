package com.alexandr44.weatherclient.client.integration;

import com.alexandr44.weatherclient.client.WeatherClient;
import com.alexandr44.weatherclient.config.FeignConfig;
import com.alexandr44.weatherclient.config.WeatherClientConfig;
import com.alexandr44.weatherclient.dto.WeatherResponse;
import com.alexandr44.weatherclient.openweather.OpenWeatherClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.http.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import wiremock.org.apache.commons.io.IOUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


@SpringBootTest(
    classes = {WeatherClientConfig.class, FeignConfig.class},
    properties = {
        "weather.sdk.url=http://localhost:8080",
        "weather.sdk.units=metric",
        "weather.sdk.lang=en",
        "weather.sdk.apiKey=123456",
        "weather.sdk.mode=POLLING",
        "weather.sdk.polling-timeout-sec=5",
    }
)
@Import({FeignAutoConfiguration.class, HttpMessageConvertersAutoConfiguration.class, JacksonAutoConfiguration.class})
@EnableAutoConfiguration
public class WeatherClientIntegrationPollingModeTest extends BaseWireMockTest {

    private static final Map<String, String> COMMON_PARAMS_MAP =
        Map.of("appid", "123456", "units", "metric", "lang", "en");

    @Autowired
    private WeatherClient weatherClient;
    @SpyBean
    private OpenWeatherClient openWeatherClient;

    final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @SneakyThrows
    void testWeatherRequestPollingMode() {
        final String city = "Ufa";

        final String openWeatherResponseJson = readFromFile("json/OpenWeatherResponse.json");
        final Map<String, String> params = new HashMap<>(Map.of("q", city));
        params.putAll(COMMON_PARAMS_MAP);
        stubGet(
            "/weather",
            params,
            openWeatherResponseJson,
            HttpStatus.OK
        );

        final WeatherResponse weatherResponse = weatherClient.requestWeather(city);

        final String expectedResponseJson = readFromFile("json/WeatherResponse.json");
        final WeatherResponse expectedResponse = objectMapper.readValue(expectedResponseJson, WeatherResponse.class);

        assertEquals(expectedResponse, weatherResponse);

        Thread.sleep(22_000);
        verify(openWeatherClient, times(5))
            .getWeatherByCity(anyString(), anyString(), anyString(), anyString());
    }

    @SneakyThrows
    protected String readFromFile(final String path) {
        try (InputStream inputStream = WeatherClientIntegrationPollingModeTest.class.getClassLoader().getResourceAsStream(path)) {
            return IOUtils.toString(Objects.requireNonNull(inputStream), StandardCharsets.UTF_8);
        }
    }

}
