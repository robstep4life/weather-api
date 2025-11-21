package com.weatherapp.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class RateLimitInterceptor implements HandlerInterceptor {

    private final int maxRequests;
    private final long durationMillis;
    private final ConcurrentHashMap<String, RequestCounter> requestCounts = new ConcurrentHashMap<>();

    public RateLimitInterceptor(int maxRequests, int durationSeconds) {
        this.maxRequests = maxRequests;
        this.durationMillis = durationSeconds * 1000L;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String clientIp = getClientIp(request);
        String key = "rate_limit:" + clientIp;
        
        RequestCounter counter = requestCounts.computeIfAbsent(key, k -> new RequestCounter());
        
        if (counter.isExpired(durationMillis)) {
            counter.reset();
        }
        
        if (counter.incrementAndGet() > maxRequests) {
            log.warn("Rate limit exceeded for IP: {}", clientIp);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write("Rate limit exceeded. Please try again later.");
            return false;
        }
        
        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null && !xfHeader.isEmpty()) {
            return xfHeader.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private static class RequestCounter {
        private final AtomicInteger count = new AtomicInteger(0);
        private long lastResetTime = System.currentTimeMillis();

        public int incrementAndGet() {
            return count.incrementAndGet();
        }

        public boolean isExpired(long durationMillis) {
            return System.currentTimeMillis() - lastResetTime > durationMillis;
        }

        public void reset() {
            count.set(0);
            lastResetTime = System.currentTimeMillis();
        }
        
        public int getCount() {
            return count.get();
        }
    }
}
