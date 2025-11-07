package com.alexandr44.weatherclient.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class WeatherResponse {

    private Weather weather;
    private Temperature temperature;
    private int visibility;
    private Wind wind;
    private long datetime;
    private Sys sys;
    private int timezone;
    private String name;

    @Data
    public static class Weather {
        private String main;
        private String description;
    }

    @Data
    public static class Temperature {
        private double temp;

        @JsonProperty("feels_like")
        private double feelsLike;
    }

    @Data
    public static class Wind {
        private double speed;
    }

    @Data
    public static class Sys {
        private long sunrise;
        private long sunset;
    }
}