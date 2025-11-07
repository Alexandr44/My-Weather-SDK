package com.alexandr44.weatherclient.openweather;

import com.alexandr44.weatherclient.dto.OpenWeatherResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "OpenWeatherClient",
    url = "${weather.sdk.url}"
)
public interface OpenWeatherClient {

    @GetMapping("/weather")
    ResponseEntity<OpenWeatherResponse> getWeatherByCity(
        @RequestParam("q") String query,
        @RequestParam("appid") String openWeatherMapKey,
        @RequestParam("units") String units,
        @RequestParam("lang") String lang
    );

}
