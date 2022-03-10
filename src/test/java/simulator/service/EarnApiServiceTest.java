package simulator.service;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EarnApiServiceTest {

    @Test
    public void testGetALKTrades() throws Exception {
        EarnApiService instance = new EarnApiService();
        List<Map<String, String>> expResult = null;
        List<Map<String, String>> result = instance.getALKTrades();
        assertNotEquals(null, result);
    }

    @Test
    public void testGetTradesForOneAccount2() throws Exception {
        EarnApiService instance = new EarnApiService();
        List<Map<String, String>> transactions = instance.getALKTrades();
        String result = "";
        for (Map<String, String> transaction : transactions) {
            if (transaction.get("account").equals("0xc85ef6c29ffa2f9fc5504433a350103e6237adb2")) {
                System.out.println(transaction.get("timestamp"));
                System.out.println(transaction.get("topic"));
                System.out.println(transaction.get("txHash"));
            }
        }

    }

    @Test
    public void testGetTradesForOneAccount() throws Exception {
        EarnApiService instance = new EarnApiService();
        List<Map<String, String>> transactions = instance.getALKTrades();
        String result = "";
        for (Map<String, String> transaction : transactions) {
            if (transaction.get("account").equals("0x8337d8cdf3d591b2ee45b82e43a1c19b3ef3c196")) {
                result = transaction.get("0x8906412b2972cac002a8da4efec4169962c2adc48443aebaa01aafdd83ee7e74");
            }
        }
        String expResult = "0x7044ea1cc8809189dfa42ef0a1f7d02431d6442b4dcb836873d3977a22f4a20e";
        assertNotEquals(expResult, result);
    }

}
