package com.alexandr44.weatherclient.client.integration;

import com.alexandr44.weatherclient.client.WeatherClient;
import com.alexandr44.weatherclient.config.FeignConfig;
import com.alexandr44.weatherclient.dto.WeatherResponse;
import com.alexandr44.weatherclient.dto.WeatherSdkProperties;
import com.alexandr44.weatherclient.enums.WeatherSdkMode;
import com.alexandr44.weatherclient.exception.WeatherException;
import com.alexandr44.weatherclient.client.WeatherClientFactory;
import com.alexandr44.weatherclient.openweather.OpenWeatherClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.HttpStatus;
import wiremock.org.apache.commons.io.IOUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;


@SpringBootTest(
    classes = {FeignConfig.class},
    properties = {
        "weather.sdk.url=http://localhost:8080"
    }
)
@EnableAutoConfiguration
public class WeatherClientIntegrationTest extends BaseWireMockTest {

    private static final Map<String, String> COMMON_PARAMS_MAP =
        Map.of("appid", "123456", "units", "metric", "lang", "en");

    @Autowired
    private WeatherClientFactory weatherClientFactory;
    @SpyBean
    private OpenWeatherClient openWeatherClient;

    final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void before() {
        weatherClientFactory.shutdownAll();
    }

    @Test
    void contextLoads() {
        assertNotNull(weatherClientFactory);
        final WeatherClient weatherClient = weatherClientFactory.create(
            new WeatherSdkProperties("123456")
        );
        assertNotNull(weatherClient);
    }

    @Test
    @SneakyThrows
    void testWeatherRequestSuccess() {
        final String city = "Ufa";

        final String openWeatherResponseJson = readFromFile("json/OpenWeatherResponse.json");
        final Map<String, String> params = new HashMap<>(Map.of("q", city.toLowerCase()));
        params.putAll(COMMON_PARAMS_MAP);
        stubGet(
            "/weather",
            params,
            openWeatherResponseJson,
            HttpStatus.OK
        );

        final WeatherClient weatherClient = weatherClientFactory.create(
            new WeatherSdkProperties("123456")
        );
        final WeatherResponse weatherResponse = weatherClient.requestWeather(city);

        final String expectedResponseJson = readFromFile("json/WeatherResponse.json");
        final WeatherResponse expectedResponse = objectMapper.readValue(expectedResponseJson, WeatherResponse.class);

        assertEquals(expectedResponse, weatherResponse);
    }

    @Test
    void testWeatherRequestFailed() {
        final String city = "Ufa";

        final String openWeatherResponseJson = readFromFile("json/OpenWeatherResponse.json");
        final Map<String, String> params = new HashMap<>(Map.of("q", city.toLowerCase()));
        params.putAll(COMMON_PARAMS_MAP);
        stubGet(
            "/weather",
            params,
            openWeatherResponseJson,
            HttpStatus.GATEWAY_TIMEOUT
        );

        final WeatherClient weatherClient = weatherClientFactory.create(
            new WeatherSdkProperties("123456")
        );
        final WeatherException weatherException = assertThrows(
            WeatherException.class,
            () -> weatherClient.requestWeather(city)
        );

        assertTrue(
            weatherException.getMessage().contains("got response status " + HttpStatus.GATEWAY_TIMEOUT.value()),
            "Error message is " + weatherException.getMessage()
        );
        assertTrue(
            weatherException.getMessage().contains(city.toLowerCase()),
            "Error message is " + weatherException.getMessage()
        );
    }

    @Test
    @SneakyThrows
    void testWeatherRequestCacheSuccess() {
        final String city = "Ufa";
        final int requestCount = 10;
        final List<WeatherResponse> weatherResponses = new ArrayList<>();

        final String openWeatherResponseJson = readFromFile("json/OpenWeatherResponse.json");
        final Map<String, String> params = new HashMap<>(Map.of("q", city.toLowerCase()));
        params.putAll(COMMON_PARAMS_MAP);
        stubGet(
            "/weather",
            params,
            openWeatherResponseJson,
            HttpStatus.OK
        );

        final WeatherClient weatherClient = weatherClientFactory.create(
            new WeatherSdkProperties("123456")
        );
        for (int i = 0; i < requestCount; i++) {
            weatherResponses.add(
                weatherClient.requestWeather(city)
            );
            Thread.sleep(100);
        }

        final String expectedResponseJson = readFromFile("json/WeatherResponse.json");
        final WeatherResponse expectedResponse = objectMapper.readValue(expectedResponseJson, WeatherResponse.class);
        weatherResponses.forEach(weatherResponse -> assertEquals(expectedResponse, weatherResponse));

        verify(openWeatherClient, times(1))
            .getWeatherByCity(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @SneakyThrows
    void testWeatherRequestPollingMode() {
        final String city = "Ufa";

        final String openWeatherResponseJson = readFromFile("json/OpenWeatherResponse.json");
        final Map<String, String> params = new HashMap<>(Map.of("q", city.toLowerCase()));
        params.putAll(COMMON_PARAMS_MAP);
        stubGet(
            "/weather",
            params,
            openWeatherResponseJson,
            HttpStatus.OK
        );

        final WeatherClient weatherClient = weatherClientFactory.create(
            new WeatherSdkProperties("123456")
                .setMode(WeatherSdkMode.POLLING)
                .setPollingTimeoutSec(5)
        );
        final WeatherResponse weatherResponse = weatherClient.requestWeather(city);

        final String expectedResponseJson = readFromFile("json/WeatherResponse.json");
        final WeatherResponse expectedResponse = objectMapper.readValue(expectedResponseJson, WeatherResponse.class);

        assertEquals(expectedResponse, weatherResponse);

        Thread.sleep(22_000);
        verify(openWeatherClient, times(5))
            .getWeatherByCity(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @SneakyThrows
    void testWeatherClientTheSameObject() {
        final String apiKey1 = "123456";
        final String apiKey2 = "654321";
        final WeatherClient weatherClient1 = weatherClientFactory.create(
            new WeatherSdkProperties(apiKey1)
        );
        final WeatherClient weatherClient2 = weatherClientFactory.create(
            new WeatherSdkProperties(apiKey1)
        );
        final WeatherClient weatherClient3 = weatherClientFactory.create(
            new WeatherSdkProperties(apiKey2)
        );

        assertSame(weatherClient1, weatherClient2);
        assertEquals(weatherClient1, weatherClient2);

        assertNotSame(weatherClient1, weatherClient3);
        assertNotEquals(weatherClient1, weatherClient3);
    }

    @Test
    @SneakyThrows
    void testWeatherClientParallelRequest() {
        final String city = "Ufa";
        final String apiKey = "123456";

        final String openWeatherResponseJson = readFromFile("json/OpenWeatherResponse.json");
        final Map<String, String> params = new HashMap<>(Map.of("q", city.toLowerCase()));
        params.putAll(COMMON_PARAMS_MAP);
        stubGet(
            "/weather",
            params,
            openWeatherResponseJson,
            HttpStatus.OK
        );

        final WeatherClient weatherClient1 = weatherClientFactory.create(
            new WeatherSdkProperties(apiKey)
        );
        final WeatherClient weatherClient2 = weatherClientFactory.create(
            new WeatherSdkProperties(apiKey)
        );
        final CompletableFuture<WeatherResponse> future1 = CompletableFuture.supplyAsync(() -> {
            try {
                return weatherClient1.requestWeather(city);
            } catch (WeatherException e) {
                throw new RuntimeException(e);
            }
        });
        final CompletableFuture<WeatherResponse> future2 = CompletableFuture.supplyAsync(() -> {
            try {
                return weatherClient2.requestWeather(city);
            } catch (WeatherException e) {
                throw new RuntimeException(e);
            }
        });
        CompletableFuture.allOf(future1, future2).get();
        final WeatherResponse weatherResponse1 = future1.get();
        final WeatherResponse weatherResponse2 = future2.get();

        assertEquals(weatherResponse1, weatherResponse2);
        verify(openWeatherClient, times(1))
            .getWeatherByCity(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @SneakyThrows
    void testWeatherClientShutdown() {
        final String city = "Ufa";
        final String apiKey = "123456";
        final WeatherClient weatherClient1 = weatherClientFactory.create(
            new WeatherSdkProperties(apiKey)
        );

        weatherClientFactory.shutdown(apiKey);

        final WeatherClient weatherClient2 = weatherClientFactory.create(
            new WeatherSdkProperties(apiKey)
        );

        assertNotSame(weatherClient1, weatherClient2);
        assertNotEquals(weatherClient1, weatherClient2);

        final String openWeatherResponseJson = readFromFile("json/OpenWeatherResponse.json");
        final Map<String, String> params = new HashMap<>(Map.of("q", city.toLowerCase()));
        params.putAll(COMMON_PARAMS_MAP);
        stubGet(
            "/weather",
            params,
            openWeatherResponseJson,
            HttpStatus.OK
        );

        final WeatherException weatherException = assertThrows(
            WeatherException.class,
            () -> weatherClient1.requestWeather(city)
        );
        assertTrue(
            weatherException.getMessage().contains("has been deleted"),
            "Error message is " + weatherException.getMessage()
        );
        verify(openWeatherClient, never())
            .getWeatherByCity(anyString(), anyString(), anyString(), anyString());

        final WeatherResponse weatherResponse = weatherClient2.requestWeather(city);
        final String expectedResponseJson = readFromFile("json/WeatherResponse.json");
        final WeatherResponse expectedResponse = objectMapper.readValue(expectedResponseJson, WeatherResponse.class);
        assertEquals(expectedResponse, weatherResponse);

        verify(openWeatherClient, times(1))
            .getWeatherByCity(anyString(), anyString(), anyString(), anyString());
    }

        @SneakyThrows
    protected String readFromFile(final String path) {
        try (InputStream inputStream = WeatherClientIntegrationTest.class.getClassLoader().getResourceAsStream(path)) {
            return IOUtils.toString(Objects.requireNonNull(inputStream), StandardCharsets.UTF_8);
        }
    }

}
