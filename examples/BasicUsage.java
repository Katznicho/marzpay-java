import com.marzpay.MarzPay;
import com.marzpay.models.MarzPayConfig;
import com.marzpay.exceptions.MarzPayException;
import java.util.Map;

/**
 * Basic usage example for MarzPay Java SDK
 */
public class BasicUsage {
    
    public static void main(String[] args) {
        // Initialize SDK
        MarzPayConfig config = new MarzPayConfig(
            "your_api_key",
            "your_api_secret",
            "https://wallet.wearemarz.com/api/v1",
            30000,
            true
        );
        
        MarzPay marzPay = new MarzPay(config);
        
        try {
            // Test connection
            if (marzPay.testConnection()) {
                System.out.println("✅ Successfully connected to MarzPay API");
            } else {
                System.out.println("❌ Failed to connect to MarzPay API");
                return;
            }
            
            // Collect money
            Map<String, Object> collectionResponse = marzPay.collections.collectMoney(
                "+256700000000",
                1000,
                null,
                "Payment for services",
                "UG",
                null
            );
            System.out.println("Collection Response: " + collectionResponse);
            
            // Send money
            Map<String, Object> disbursementResponse = marzPay.disbursements.sendMoney(
                "+256700000000",
                1000,
                null,
                "Payment to customer",
                "UG",
                null
            );
            System.out.println("Disbursement Response: " + disbursementResponse);
            
            // Verify phone number
            Map<String, Object> verificationResponse = marzPay.phoneVerification.verifyPhoneNumber("+256700000000");
            System.out.println("Verification Response: " + verificationResponse);
            
        } catch (MarzPayException e) {
            System.out.println("MarzPay Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("General Error: " + e.getMessage());
        } finally {
            marzPay.close();
        }
    }
}
