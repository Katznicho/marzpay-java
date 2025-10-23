package com.marzpay.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marzpay.exceptions.MarzPayException;
import com.marzpay.models.MarzPayConfig;
import okhttp3.*;

import java.io.IOException;
import java.util.Map;

/**
 * Services API for service management
 */
public class ServicesAPI {
    
    private final OkHttpClient httpClient;
    private final MarzPayConfig config;
    private final ObjectMapper objectMapper;
    
    public ServicesAPI(OkHttpClient httpClient, MarzPayConfig config, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.config = config;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Get available services
     * 
     * @return Available services
     */
    public Map<String, Object> getServices() throws MarzPayException {
        try {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/services")
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to get services: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to get services: " + e.getMessage(), e);
        }
    }
}
