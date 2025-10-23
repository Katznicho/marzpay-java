package com.marzpay;

import com.marzpay.api.*;
import com.marzpay.exceptions.MarzPayException;
import com.marzpay.models.MarzPayConfig;
import com.marzpay.utils.PhoneNumberUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import okhttp3.*;

import java.io.IOException;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Main MarzPay SDK client for Java
 * 
 * @param config Configuration object containing API credentials and settings
 */
public class MarzPay {
    
    private final MarzPayConfig config;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    // API modules
    public final CollectionsAPI collections;
    public final DisbursementsAPI disbursements;
    public final PhoneVerificationAPI phoneVerification;
    public final AccountsAPI accounts;
    public final BalanceAPI balance;
    public final TransactionsAPI transactions;
    public final ServicesAPI services;
    public final WebhooksAPI webhooks;
    
    public MarzPay(MarzPayConfig config) {
        this.config = config;
        
        // Validate configuration
        if (config.getApiKey() == null || config.getApiKey().trim().isEmpty()) {
            throw new IllegalArgumentException("API key cannot be blank");
        }
        if (config.getApiSecret() == null || config.getApiSecret().trim().isEmpty()) {
            throw new IllegalArgumentException("API secret cannot be blank");
        }
        
        // Initialize HTTP client
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(config.getTimeout(), TimeUnit.MILLISECONDS)
                .readTimeout(config.getTimeout(), TimeUnit.MILLISECONDS)
                .writeTimeout(config.getTimeout(), TimeUnit.MILLISECONDS)
                .addInterceptor(new AuthInterceptor(config.getApiKey(), config.getApiSecret()))
                .addInterceptor(new LoggingInterceptor(config.isDebug()))
                .build();
        
        // Initialize ObjectMapper
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        
        // Initialize API modules
        this.collections = new CollectionsAPI(httpClient, config, objectMapper);
        this.disbursements = new DisbursementsAPI(httpClient, config, objectMapper);
        this.phoneVerification = new PhoneVerificationAPI(httpClient, config, objectMapper);
        this.accounts = new AccountsAPI(httpClient, config, objectMapper);
        this.balance = new BalanceAPI(httpClient, config, objectMapper);
        this.transactions = new TransactionsAPI(httpClient, config, objectMapper);
        this.services = new ServicesAPI(httpClient, config, objectMapper);
        this.webhooks = new WebhooksAPI(httpClient, config, objectMapper);
    }
    
    /**
     * Test the API connection
     */
    public boolean testConnection() {
        try {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/accounts")
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                return response.isSuccessful();
            }
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * Get account information
     */
    public Map<String, Object> getAccountInfo() throws MarzPayException {
        try {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/accounts")
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to get account info: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to get account info: " + e.getMessage(), e);
        }
    }
    
    /**
     * Format phone number to international format
     */
    public String formatPhoneNumber(String phoneNumber) {
        return PhoneNumberUtils.formatPhoneNumber(phoneNumber);
    }
    
    /**
     * Validate phone number format
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        return PhoneNumberUtils.isValidPhoneNumber(phoneNumber);
    }
    
    /**
     * Generate a unique reference
     */
    public String generateReference() {
        return UUID.randomUUID().toString();
    }
    
    /**
     * Generate a reference with custom prefix
     */
    public String generateReference(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
    
    /**
     * Close the HTTP client
     */
    public void close() {
        httpClient.dispatcher().executorService().shutdown();
        httpClient.connectionPool().evictAll();
    }
    
    /**
     * Auth interceptor for Basic Authentication
     */
    private static class AuthInterceptor implements Interceptor {
        private final String credentials;
        
        public AuthInterceptor(String apiKey, String apiSecret) {
            this.credentials = Base64.getEncoder().encodeToString((apiKey + ":" + apiSecret).getBytes());
        }
        
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request originalRequest = chain.request();
            Request authenticatedRequest = originalRequest.newBuilder()
                    .header("Authorization", "Basic " + credentials)
                    .header("User-Agent", "MarzPay-Java-SDK/1.0.0")
                    .build();
            return chain.proceed(authenticatedRequest);
        }
    }
    
    /**
     * Logging interceptor for debug mode
     */
    private static class LoggingInterceptor implements Interceptor {
        private final boolean debug;
        
        public LoggingInterceptor(boolean debug) {
            this.debug = debug;
        }
        
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            
            if (debug) {
                System.out.println("MarzPay Request: " + request.method() + " " + request.url());
            }
            
            Response response = chain.proceed(request);
            
            if (debug) {
                System.out.println("MarzPay Response: " + response.code() + " " + response.message());
            }
            
            return response;
        }
    }
}
