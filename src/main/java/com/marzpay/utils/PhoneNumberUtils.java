package com.marzpay.utils;

import java.util.regex.Pattern;

/**
 * Utility class for phone number operations
 */
public class PhoneNumberUtils {
    
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?256[0-9]{9}$");
    
    /**
     * Format phone number to international format (+256XXXXXXXXX)
     * 
     * @param phoneNumber Raw phone number
     * @return Formatted phone number with country code
     */
    public static String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be null or empty");
        }
        
        // Remove all non-digit characters except +
        String cleaned = phoneNumber.replaceAll("[^\\d+]", "");
        
        // Remove + if present
        cleaned = cleaned.replace("+", "");
        
        // Add 256 country code if not present
        if (!cleaned.startsWith("256")) {
            if (cleaned.startsWith("0")) {
                // Remove leading 0 and add 256
                cleaned = "256" + cleaned.substring(1);
            } else {
                // Add 256 prefix
                cleaned = "256" + cleaned;
            }
        }
        
        return "+" + cleaned;
    }
    
    /**
     * Validate phone number format
     * 
     * @param phoneNumber Phone number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        
        String formatted = formatPhoneNumber(phoneNumber);
        return PHONE_PATTERN.matcher(formatted).matches();
    }
    
    /**
     * Extract country code from phone number
     * 
     * @param phoneNumber Phone number
     * @return Country code (e.g., "256")
     */
    public static String extractCountryCode(String phoneNumber) {
        String formatted = formatPhoneNumber(phoneNumber);
        return formatted.substring(1, 4); // Remove + and get first 3 digits
    }
    
    /**
     * Extract local number from phone number
     * 
     * @param phoneNumber Phone number
     * @return Local number without country code
     */
    public static String extractLocalNumber(String phoneNumber) {
        String formatted = formatPhoneNumber(phoneNumber);
        return formatted.substring(4); // Remove +256
    }
}
