package com.weatherapp.service;

import com.weatherapp.model.WeatherResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WeatherService {

    private final WeatherApiClient weatherApiClient;
    private final WeatherCacheService cacheService;

    public WeatherService(WeatherApiClient weatherApiClient, WeatherCacheService cacheService) {
        this.weatherApiClient = weatherApiClient;
        this.cacheService = cacheService;
    }

    public WeatherResponse getWeather(String city) {
        WeatherResponse cachedWeather = cacheService.getCachedWeatherData(city);
        if (cachedWeather != null) {
            return cachedWeather;
        }

        WeatherApiClient.WeatherData weatherData = weatherApiClient.fetchWeatherData(city);
        
        WeatherResponse weatherResponse = new WeatherResponse(
            weatherData.city,
            weatherData.country,
            weatherData.temperature,
            weatherData.description,
            weatherData.humidity,
            weatherData.windSpeed
        );
        
        cacheService.cacheWeatherData(city, weatherResponse);
        
        return weatherResponse;
    }
}
