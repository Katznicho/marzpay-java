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
 * Disbursements API for sending money to customers
 */
public class DisbursementsAPI {
    
    private final OkHttpClient httpClient;
    private final MarzPayConfig config;
    private final ObjectMapper objectMapper;
    
    public DisbursementsAPI(OkHttpClient httpClient, MarzPayConfig config, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.config = config;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Send money to a customer
     * 
     * @param phoneNumber Customer's phone number
     * @param amount Amount to send
     * @param reference Unique reference for the transaction
     * @param description Description of the payment
     * @param country Country code (default: UG)
     * @param callbackUrl Optional callback URL
     * @return Send money response
     */
    public Map<String, Object> sendMoney(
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
                    .addFormDataPart("description", description != null ? description : "Payment to customer")
                    .addFormDataPart("country", country != null ? country : "UG")
                    .addFormDataPart("callback_url", callbackUrl != null ? callbackUrl : "")
                    .build();
            
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/send-money")
                    .post(requestBody)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to send money: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to send money: " + e.getMessage(), e);
        }
    }
    
    /**
     * Send money with minimal parameters
     * 
     * @param phoneNumber Customer's phone number
     * @param amount Amount to send
     * @return Send money response
     */
    public Map<String, Object> sendMoney(String phoneNumber, int amount) throws MarzPayException {
        return sendMoney(phoneNumber, amount, null, null, null, null);
    }
    
    /**
     * Get send money details by UUID
     * 
     * @param uuid Send money UUID
     * @return Send money details
     */
    public Map<String, Object> getSendMoneyDetails(String uuid) throws MarzPayException {
        try {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/send-money/" + uuid)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to get send money details: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to get send money details: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get available disbursement services
     * 
     * @return Available services
     */
    public Map<String, Object> getServices() throws MarzPayException {
        try {
            Request request = new Request.Builder()
                    .url(config.getBaseUrl() + "/send-money/services")
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new MarzPayException("Failed to get disbursement services: " + response.message());
                }
                
                String responseBody = response.body().string();
                return objectMapper.readValue(responseBody, Map.class);
            }
        } catch (IOException e) {
            throw new MarzPayException("Failed to get disbursement services: " + e.getMessage(), e);
        }
    }
}
