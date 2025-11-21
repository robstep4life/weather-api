package com.weatherapp.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WeatherResponse {
    private String city;
    private String country;
    private double temperature;
    private String description;
    private double humidity;
    private double windSpeed;
    private LocalDateTime timestamp;
    
    public WeatherResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    public WeatherResponse(String city, String country, double temperature, 
                          String description, double humidity, double windSpeed) {
        this.city = city;
        this.country = country;
        this.temperature = temperature;
        this.description = description;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.timestamp = LocalDateTime.now();
    }
}
