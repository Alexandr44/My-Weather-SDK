package com.alexandr44.weatherclient.exception;

import java.io.Serial;

public class WeatherException extends Exception {

    @Serial
    private static final long serialVersionUID = 5849876041563762993L;

    public WeatherException(String message) {
        super(message);
    }

}
