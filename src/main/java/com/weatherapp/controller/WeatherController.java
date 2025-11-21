package com.weatherapp.controller;

import com.weatherapp.model.WeatherResponse;
import com.weatherapp.service.WeatherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/{city}")
    public ResponseEntity<WeatherResponse> getWeather(@PathVariable String city) {
        log.info("Received weather request for city: {}", city);
        
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City parameter cannot be empty");
        }
        
        WeatherResponse weather = weatherService.getWeather(city.trim());
        return ResponseEntity.ok(weather);
    }
}
