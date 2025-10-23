package com.marzpay.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marzpay.exceptions.MarzPayException;
import com.marzpay.models.MarzPayConfig;
import com.marzpay.utils.PhoneNumberUtils;
import okhttp3.*;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

/**
 * Collections API for collecting money from customers
 */
public class CollectionsAPI {
    
    private final OkHttpClient httpClient;
    private final MarzPayConfig config;
    private final ObjectMapper objectMapper;
    
    public CollectionsAPI(OkHttpClient httpClient, MarzPayConfig config, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.config = config;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Collect money from a customer
     * 
     * @param phoneNumber Customer's phone number
     * @param amount Amount to collect
     * @param reference Unique reference for the transaction
     * @param description Description of the payment
     * @param country Country code (default: UG)
     * @param callbackUrl Optional callback URL
     * @return Collection response
     */
    public Map<String, Object> collectMoney(
            String phoneNumber,
            int amount,
            String reference,
            String description,
            String country,
            String callbackUrl
    ) throws MarzPayException {
        try {
            String formattedPhone = PhoneNumberUtils.formatPhoneNumber(phoneNumber);
            String transactionReference = reference != null ? reference : UUID.randomUUID().toString();
            
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("phone_number", formattedPhone)
                    .addFormDataPart("amount", String.valueOf(amount))
                    .addFormDataPart("reference", transactionReference)
                    .addFormDataPart("description", description != null ? description : "Payment for services")
                    .addFormDataPart("country", country != null ? country : "UG")
                    .addFormDataPart("callback_url", callbackUrl != null ? callbackUrl : "")
                    .build();
            
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/collect-money")
                    .post(requestBody)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to collect money: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to collect money: " + e.getMessage(), e);
        }
    }
    
    /**
     * Collect money with minimal parameters
     * 
     * @param phoneNumber Customer's phone number
     * @param amount Amount to collect
     * @return Collection response
     */
    public Map<String, Object> collectMoney(String phoneNumber, int amount) throws MarzPayException {
        return collectMoney(phoneNumber, amount, null, null, null, null);
    }
    
    /**
     * Get collection details by UUID
     * 
     * @param uuid Collection UUID
     * @return Collection details
     */
    public Map<String, Object> getCollectionDetails(String uuid) throws MarzPayException {
        try {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/collect-money/" + uuid)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to get collection details: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to get collection details: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get available collection services
     * 
     * @return Available services
     */
    public Map<String, Object> getServices() throws MarzPayException {
        try {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/collect-money/services")
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to get collection services: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to get collection services: " + e.getMessage(), e);
        }
    }
}
