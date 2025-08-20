package com.famliy.family.api.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class LoggingConfig extends OncePerRequestFilter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();
        
        try {
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            logRequestResponse(requestWrapper, responseWrapper, duration);
            responseWrapper.copyBodyToResponse();
        }
    }

    private void logRequestResponse(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response, long duration) {
        try {
            Map<String, Object> logData = new HashMap<>();
            logData.put("timestamp", System.currentTimeMillis());
            logData.put("method", request.getMethod());
            logData.put("uri", request.getRequestURI());
            logData.put("query", request.getQueryString());
            logData.put("status", response.getStatus());
            logData.put("duration", duration);
            logData.put("remoteAddr", request.getRemoteAddr());
            logData.put("userAgent", request.getHeader("User-Agent"));
            
            // Log request body for POST/PUT requests
            if ("POST".equalsIgnoreCase(request.getMethod()) || "PUT".equalsIgnoreCase(request.getMethod())) {
                String requestBody = new String(request.getContentAsByteArray());
                if (!requestBody.isEmpty()) {
                    logData.put("requestBody", requestBody);
                }
            }
            
            // Log response body for non-2xx responses
            if (response.getStatus() >= 400) {
                String responseBody = new String(response.getContentAsByteArray());
                if (!responseBody.isEmpty()) {
                    logData.put("responseBody", responseBody);
                }
            }
            
            log.info("API Request/Response: {}", objectMapper.writeValueAsString(logData));
        } catch (JsonProcessingException e) {
            log.error("Error serializing log data", e);
        }
    }
}