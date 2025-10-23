package com.marzpay.models;

/**
 * Configuration class for MarzPay SDK
 */
public class MarzPayConfig {
    private final String apiKey;
    private final String apiSecret;
    private final String baseUrl;
    private final long timeout;
    private final boolean debug;
    
    /**
     * Constructor with required parameters
     * 
     * @param apiKey Your MarzPay API key
     * @param apiSecret Your MarzPay API secret
     */
    public MarzPayConfig(String apiKey, String apiSecret) {
        this(apiKey, apiSecret, "https://wallet.wearemarz.com/api/v1", 30000, false);
    }
    
    /**
     * Full constructor
     * 
     * @param apiKey Your MarzPay API key
     * @param apiSecret Your MarzPay API secret
     * @param baseUrl Base URL for MarzPay API
     * @param timeout Request timeout in milliseconds
     * @param debug Enable debug logging
     */
    public MarzPayConfig(String apiKey, String apiSecret, String baseUrl, long timeout, boolean debug) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("API key cannot be blank");
        }
        if (apiSecret == null || apiSecret.trim().isEmpty()) {
            throw new IllegalArgumentException("API secret cannot be blank");
        }
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Base URL cannot be blank");
        }
        if (timeout <= 0) {
            throw new IllegalArgumentException("Timeout must be positive");
        }
        
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.baseUrl = baseUrl;
        this.timeout = timeout;
        this.debug = debug;
    }
    
    public String getApiKey() {
        return apiKey;
    }
    
    public String getApiSecret() {
        return apiSecret;
    }
    
    public String getBaseUrl() {
        return baseUrl;
    }
    
    public long getTimeout() {
        return timeout;
    }
    
    public boolean isDebug() {
        return debug;
    }
    
    @Override
    public String toString() {
        return "MarzPayConfig{" +
                "baseUrl='" + baseUrl + '\'' +
                ", timeout=" + timeout +
                ", debug=" + debug +
                '}';
    }
}
