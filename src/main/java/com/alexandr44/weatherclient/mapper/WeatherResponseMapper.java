package com.alexandr44.weatherclient.mapper;

import com.alexandr44.weatherclient.dto.OpenWeatherResponse;
import com.alexandr44.weatherclient.dto.WeatherResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WeatherResponseMapper {
    @Mapping(target = "temperature.temp", source = "main.temp")
    @Mapping(target = "temperature.feelsLike", source = "main.feelsLike")
    @Mapping(target = "weather", expression = "java(mapWeatherList(openWeatherResponse))")
    @Mapping(target = "visibility", source = "visibility")
    @Mapping(target = "wind.speed", source = "wind.speed")
    @Mapping(target = "sys.sunrise", source = "sys.sunrise")
    @Mapping(target = "sys.sunset", source = "sys.sunset")
    @Mapping(target = "datetime", source = "dt")
    @Mapping(target = "timezone", source = "timezone")
    @Mapping(target = "name", source = "name")
    WeatherResponse toWeatherResponse(OpenWeatherResponse openWeatherResponse);

    default WeatherResponse.Weather mapWeatherList(final OpenWeatherResponse source) {
        final WeatherResponse.Weather targetWeather = new WeatherResponse.Weather();
        if (source.getWeather() != null && !source.getWeather().isEmpty()) {
            final OpenWeatherResponse.Weather sourceWeather = source.getWeather().getFirst();
            targetWeather.setMain(sourceWeather.getMain());
            targetWeather.setDescription(sourceWeather.getDescription());
        }
        return targetWeather;
    }

}
