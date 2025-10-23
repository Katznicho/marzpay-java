package com.marzpay.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marzpay.exceptions.MarzPayException;
import com.marzpay.models.MarzPayConfig;
import okhttp3.*;

import java.io.IOException;
import java.util.Map;

/**
 * Transactions API for transaction management
 */
public class TransactionsAPI {
    
    private final OkHttpClient httpClient;
    private final MarzPayConfig config;
    private final ObjectMapper objectMapper;
    
    public TransactionsAPI(OkHttpClient httpClient, MarzPayConfig config, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.config = config;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Get transaction history
     * 
     * @return Transaction history
     */
    public Map<String, Object> getTransactions() throws MarzPayException {
        try {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/transactions")
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to get transactions: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to get transactions: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get transaction by ID
     * 
     * @param transactionId Transaction ID
     * @return Transaction details
     */
    public Map<String, Object> getTransaction(String transactionId) throws MarzPayException {
        try {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/transactions/" + transactionId)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to get transaction: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to get transaction: " + e.getMessage(), e);
        }
    }
}
