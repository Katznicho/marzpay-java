package com.marzpay.exceptions;

/**
 * Custom exception class for MarzPay SDK errors
 */
public class MarzPayException extends Exception {
    private final String errorCode;
    private final Integer statusCode;
    
    /**
     * Constructor with message
     * 
     * @param message Error message
     */
    public MarzPayException(String message) {
        super(message);
        this.errorCode = null;
        this.statusCode = null;
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message Error message
     * @param cause Original exception that caused this error
     */
    public MarzPayException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = null;
        this.statusCode = null;
    }
    
    /**
     * Constructor with all parameters
     * 
     * @param message Error message
     * @param cause Original exception that caused this error
     * @param errorCode Optional error code from API response
     * @param statusCode Optional HTTP status code
     */
    public MarzPayException(String message, Throwable cause, String errorCode, Integer statusCode) {
        super(message, cause);
        this.errorCode = errorCode;
        this.statusCode = statusCode;
    }
    
    /**
     * Create MarzPayException from API response
     * 
     * @param message Error message
     * @param errorCode Error code from API
     * @param statusCode HTTP status code
     * @param cause Original exception
     * @return MarzPayException instance
     */
    public static MarzPayException fromApiResponse(String message, String errorCode, Integer statusCode, Throwable cause) {
        return new MarzPayException(message, cause, errorCode, statusCode);
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public Integer getStatusCode() {
        return statusCode;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("MarzPayException: ").append(getMessage());
        if (errorCode != null) {
            sb.append(" (Code: ").append(errorCode).append(")");
        }
        if (statusCode != null) {
            sb.append(" (Status: ").append(statusCode).append(")");
        }
        if (getCause() != null) {
            sb.append(" (Cause: ").append(getCause().getMessage()).append(")");
        }
        return sb.toString();
    }
}
