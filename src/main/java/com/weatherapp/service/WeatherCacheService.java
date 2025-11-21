package com.weatherapp.service;

import com.weatherapp.model.WeatherResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class WeatherCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    
    @Value("${weather.cache.ttl:43200}")
    private long cacheTtl;

    public WeatherCacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void cacheWeatherData(String city, WeatherResponse weatherResponse) {
        try {
            String key = generateCacheKey(city);
            redisTemplate.opsForValue().set(key, weatherResponse, cacheTtl, TimeUnit.SECONDS);
            log.debug("Cached weather data for city: {}", city);
        } catch (Exception e) {
            log.warn("Failed to cache weather data for city: {}", city, e);
        }
    }

    public WeatherResponse getCachedWeatherData(String city) {
        try {
            String key = generateCacheKey(city);
            Object cachedData = redisTemplate.opsForValue().get(key);
            if (cachedData instanceof WeatherResponse) {
                log.debug("Cache hit for city: {}", city);
                return (WeatherResponse) cachedData;
            }
            return null;
        } catch (Exception e) {
            log.warn("Error retrieving cached weather data for city: {}", city, e);
            return null;
        }
    }

    private String generateCacheKey(String city) {
        return "weather:" + city.toLowerCase().replace(" ", "_");
    }
}
