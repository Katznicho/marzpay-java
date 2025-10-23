package com.marzpay.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marzpay.exceptions.MarzPayException;
import com.marzpay.models.MarzPayConfig;
import com.marzpay.utils.PhoneNumberUtils;
import okhttp3.*;

import java.io.IOException;
import java.util.Map;

/**
 * Phone Verification API for verifying phone numbers
 */
public class PhoneVerificationAPI {
    
    private final OkHttpClient httpClient;
    private final MarzPayConfig config;
    private final ObjectMapper objectMapper;
    
    public PhoneVerificationAPI(OkHttpClient httpClient, MarzPayConfig config, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.config = config;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Verify a phone number
     * 
     * @param phoneNumber Phone number to verify
     * @return Verification response
     */
    public Map<String, Object> verifyPhoneNumber(String phoneNumber) throws MarzPayException {
        try {
            String formattedPhone = PhoneNumberUtils.formatPhoneNumber(phoneNumber);
            
            if (!PhoneNumberUtils.isValidPhoneNumber(formattedPhone)) {
                throw new MarzPayException("Invalid phone number format");
            }
            
            String jsonPayload = objectMapper.writeValueAsString(Map.of("phone_number", formattedPhone));
            RequestBody requestBody = RequestBody.create(jsonPayload, MediaType.get("application/json; charset=utf-8"));
            
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/phone-verification/verify")
                    .post(requestBody)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to verify phone number: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to verify phone number: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get phone verification service information
     * 
     * @return Service information
     */
    public Map<String, Object> getServiceInfo() throws MarzPayException {
        try {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/phone-verification/service-info")
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to get service info: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to get service info: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get subscription status
     * 
     * @return Subscription status
     */
    public Map<String, Object> getSubscriptionStatus() throws MarzPayException {
        try {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/phone-verification/subscription-status")
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to get subscription status: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to get subscription status: " + e.getMessage(), e);
        }
    }
}
