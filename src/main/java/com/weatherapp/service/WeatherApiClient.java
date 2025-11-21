package com.weatherapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Slf4j
@Service
public class WeatherApiClient {

    @Value("${weather.api.url}")
    private String apiUrl;

    @Value("${weather.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public WeatherApiClient() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public WeatherData fetchWeatherData(String city) {
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl(apiUrl + "/" + city)
                    .queryParam("key", apiKey)
                    .queryParam("unitGroup", "metric")
                    .queryParam("include", "current")
                    .build()
                    .toUri();

            log.info("Fetching weather data for city: {}", city);
            String response = restTemplate.getForObject(uri, String.class);
            
            return parseWeatherData(response, city);
            
        } catch (Exception e) {
            log.error("Error fetching weather data for city: {}", city, e);
            throw new WeatherApiException("Failed to fetch weather data from external API: " + e.getMessage());
        }
    }

    private WeatherData parseWeatherData(String jsonResponse, String city) throws Exception {
        JsonNode root = objectMapper.readTree(jsonResponse);
        JsonNode currentConditions = root.path("currentConditions");
        
        String address = root.path("resolvedAddress").asText();
        String country = "Unknown";
        if (address.contains(",")) {
            String[] parts = address.split(",");
            country = parts[parts.length - 1].trim();
        }
        
        double temp = currentConditions.path("temp").asDouble();
        String description = currentConditions.path("conditions").asText();
        double humidity = currentConditions.path("humidity").asDouble();
        double windSpeed = currentConditions.path("windspeed").asDouble();
        
        return new WeatherData(city, country, temp, description, humidity, windSpeed);
    }
    
    public static class WeatherData {
        public final String city;
        public final String country;
        public final double temperature;
        public final String description;
        public final double humidity;
        public final double windSpeed;
        
        public WeatherData(String city, String country, double temperature, 
                          String description, double humidity, double windSpeed) {
            this.city = city;
            this.country = country;
            this.temperature = temperature;
            this.description = description;
            this.humidity = humidity;
            this.windSpeed = windSpeed;
        }
    }
    
    public static class WeatherApiException extends RuntimeException {
        public WeatherApiException(String message) {
            super(message);
        }
    }
}
