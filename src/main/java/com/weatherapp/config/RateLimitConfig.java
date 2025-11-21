package com.weatherapp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class RateLimitConfig implements WebMvcConfigurer {

    @Value("${rate.limit.requests:100}")
    private int maxRequests;
    
    @Value("${rate.limit.duration:3600}")
    private int durationSeconds;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new RateLimitInterceptor(maxRequests, durationSeconds))
                .addPathPatterns("/api/weather/**");
    }
}
