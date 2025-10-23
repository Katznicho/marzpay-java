# MarzPay Java SDK

[![Java](https://img.shields.io/badge/Java-11+-blue.svg)](https://openjdk.java.net/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](https://opensource.org/licenses/MIT)
[![Maven Central](https://img.shields.io/maven-central/v/com.marzpay/java-sdk)](https://search.maven.org/artifact/com.marzpay/java-sdk)

Official Java SDK for the MarzPay payment platform. This SDK provides a comprehensive set of APIs for integrating MarzPay's payment services into your Java applications.

## Features

- **Collections API**: Collect money from customers via mobile money
- **Disbursements API**: Send money to customers via mobile money
- **Phone Verification API**: Verify phone numbers and retrieve user information
- **Accounts API**: Manage account information
- **Balance API**: Check account balances
- **Transactions API**: Retrieve transaction history
- **Services API**: Access available services
- **Webhooks API**: Handle webhook events
- **HTTP Client**: Powered by OkHttp for efficient HTTP communication
- **JSON Processing**: Built-in JSON serialization with Jackson
- **Thread Safety**: Thread-safe implementation for concurrent usage

## Installation

### Maven

```xml
<dependency>
    <groupId>com.marzpay</groupId>
    <artifactId>java-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```gradle
implementation 'com.marzpay:java-sdk:1.0.0'
```

### Gradle (Kotlin DSL)

```kotlin
implementation("com.marzpay:java-sdk:1.0.0")
```

## Quick Start

### 1. Initialize the SDK

```java
import com.marzpay.MarzPay;
import com.marzpay.models.MarzPayConfig;

// Create configuration
MarzPayConfig config = new MarzPayConfig(
    "your_api_key",
    "your_api_secret",
    "https://wallet.wearemarz.com/api/v1",
    30000,
    true
);

// Initialize SDK
MarzPay marzPay = new MarzPay(config);
```

### 2. Test Connection

```java
// Test API connection
boolean isConnected = marzPay.testConnection();
if (isConnected) {
    System.out.println("Successfully connected to MarzPay API");
} else {
    System.out.println("Failed to connect to MarzPay API");
}
```

### 3. Collect Money

```java
try {
    Map<String, Object> response = marzPay.collections.collectMoney(
        "+256700000000",
        1000,
        "unique_reference", // Optional
        "Payment for services",
        "UG",
        "https://your-app.com/webhook" // Optional
    );
    
    System.out.println("Collection initiated: " + response.get("status"));
    System.out.println("Transaction UUID: " + response.get("data"));
} catch (MarzPayException e) {
    System.out.println("Collection failed: " + e.getMessage());
}
```

### 4. Send Money

```java
try {
    Map<String, Object> response = marzPay.disbursements.sendMoney(
        "+256700000000",
        1000,
        "unique_reference", // Optional
        "Payment to customer",
        "UG",
        "https://your-app.com/webhook" // Optional
    );
    
    System.out.println("Disbursement initiated: " + response.get("status"));
    System.out.println("Transaction UUID: " + response.get("data"));
} catch (MarzPayException e) {
    System.out.println("Disbursement failed: " + e.getMessage());
}
```

### 5. Verify Phone Number

```java
try {
    Map<String, Object> response = marzPay.phoneVerification.verifyPhoneNumber("+256700000000");
    
    Boolean success = (Boolean) response.get("success");
    if (success != null && success) {
        System.out.println("Phone verified for: " + response.get("data"));
        System.out.println("Status: " + response.get("verification_status"));
    } else {
        System.out.println("Verification failed: " + response.get("message"));
    }
} catch (MarzPayException e) {
    System.out.println("Verification error: " + e.getMessage());
}
```

## API Reference

### Collections API

#### Collect Money

```java
Map<String, Object> response = marzPay.collections.collectMoney(
    phoneNumber,    // Customer's phone number
    amount,         // Amount to collect
    reference,      // Unique reference (optional)
    description,    // Description (optional)
    country,        // Country code (optional, default: UG)
    callbackUrl     // Callback URL (optional)
);
```

#### Get Collection Details

```java
Map<String, Object> details = marzPay.collections.getCollectionDetails("transaction_uuid");
```

#### Get Collection Services

```java
Map<String, Object> services = marzPay.collections.getServices();
```

### Disbursements API

#### Send Money

```java
Map<String, Object> response = marzPay.disbursements.sendMoney(
    phoneNumber,    // Customer's phone number
    amount,         // Amount to send
    reference,      // Unique reference (optional)
    description,    // Description (optional)
    country,        // Country code (optional, default: UG)
    callbackUrl     // Callback URL (optional)
);
```

#### Get Send Money Details

```java
Map<String, Object> details = marzPay.disbursements.getSendMoneyDetails("transaction_uuid");
```

#### Get Disbursement Services

```java
Map<String, Object> services = marzPay.disbursements.getServices();
```

### Phone Verification API

#### Verify Phone Number

```java
Map<String, Object> response = marzPay.phoneVerification.verifyPhoneNumber("+256700000000");
```

#### Get Service Information

```java
Map<String, Object> serviceInfo = marzPay.phoneVerification.getServiceInfo();
```

#### Get Subscription Status

```java
Map<String, Object> status = marzPay.phoneVerification.getSubscriptionStatus();
```

### Webhooks API

#### Verify Webhook Signature

```java
boolean isValid = marzPay.webhooks.verifySignature(
    webhookPayload,
    webhookSignature,
    webhookSecret
);
```

#### Process Webhook

```java
Map<String, Object> webhookData = marzPay.webhooks.processWebhook(webhookPayload);
```

## Configuration

### MarzPayConfig

```java
public class MarzPayConfig {
    public MarzPayConfig(String apiKey, String apiSecret)
    public MarzPayConfig(String apiKey, String apiSecret, String baseUrl, long timeout, boolean debug)
}
```

### Environment Variables

You can also configure the SDK using environment variables:

```java
MarzPayConfig config = new MarzPayConfig(
    System.getenv("MARZPAY_API_KEY"),
    System.getenv("MARZPAY_API_SECRET"),
    System.getenv("MARZPAY_BASE_URL"),
    Long.parseLong(System.getenv("MARZPAY_TIMEOUT")),
    Boolean.parseBoolean(System.getenv("MARZPAY_DEBUG"))
);
```

## Error Handling

The SDK uses custom exceptions for error handling:

```java
import com.marzpay.exceptions.MarzPayException;

try {
    Map<String, Object> response = marzPay.collections.collectMoney(
        "+256700000000",
        1000
    );
} catch (MarzPayException e) {
    System.out.println("MarzPay Error: " + e.getMessage());
    System.out.println("Error Code: " + e.getErrorCode());
    System.out.println("Status Code: " + e.getStatusCode());
} catch (Exception e) {
    System.out.println("General Error: " + e.getMessage());
}
```

## Utility Functions

### Phone Number Formatting

```java
// Format phone number to international format
String formatted = marzPay.formatPhoneNumber("0759983853");
// Result: "+256759983853"

// Validate phone number format
boolean isValid = marzPay.isValidPhoneNumber("+256759983853");
// Result: true
```

### Reference Generation

```java
// Generate unique reference
String reference = marzPay.generateReference();
// Result: "123e4567-e89b-12d3-a456-426614174000"

// Generate reference with prefix
String prefixedReference = marzPay.generateReference("PAY");
// Result: "PAY_12345678"
```

## Testing

### Unit Tests

```java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

public class MarzPayTest {
    
    @Test
    public void testPhoneNumberFormatting() {
        MarzPay marzPay = new MarzPay(testConfig);
        String formatted = marzPay.formatPhoneNumber("0759983853");
        Assertions.assertEquals("+256759983853", formatted);
    }
    
    @Test
    public void testPhoneNumberValidation() {
        MarzPay marzPay = new MarzPay(testConfig);
        boolean isValid = marzPay.isValidPhoneNumber("+256759983853");
        Assertions.assertTrue(isValid);
    }
}
```

### Integration Tests

```java
@Test
public void testCollectionFlow() throws MarzPayException {
    MarzPay marzPay = new MarzPay(realConfig);
    
    // Test connection
    Assertions.assertTrue(marzPay.testConnection());
    
    // Test collection
    Map<String, Object> response = marzPay.collections.collectMoney(
        "+256759983853",
        1000,
        null,
        "Test payment",
        "UG",
        null
    );
    
    Assertions.assertEquals("success", response.get("status"));
    Assertions.assertNotNull(response.get("data"));
}
```

## Examples

Check out the [examples](examples/) directory for complete usage examples:

- [Basic Usage](examples/BasicUsage.java)
- [Complete Workflow](examples/CompleteWorkflow.java)
- [Webhook Handling](examples/WebhookHandler.java)

## Development

### Building from Source

```bash
git clone https://github.com/Katznicho/marzpay-java.git
cd marzpay-java
mvn clean compile
```

### Running Tests

```bash
mvn test
```

### Code Style

This project follows standard Java coding conventions. Use your IDE's auto-formatter or:

```bash
mvn spotless:apply
```

## Contributing

We welcome contributions! Please see our [Contributing Guidelines](CONTRIBUTING.md) for details.

### Development Setup

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Support

- **Documentation**: [https://wallet.wearemarz.com/documentation](https://wallet.wearemarz.com/documentation)
- **Issues**: [GitHub Issues](https://github.com/Katznicho/marzpay-java/issues)
- **Email**: support@wearemarz.com

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for a list of changes and version history.
