import java.io.FileReader;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

public class ShamirSecret {

    public static void main(String[] args) {
        try {
            // Load JSON files for both test cases
            JSONObject testCase1 = new JSONObject(new FileReader("testcase1.json"));
            JSONObject testCase2 = new JSONObject(new FileReader("testcase2.json"));

            BigInteger secret1 = findSecret(testCase1);
            BigInteger secret2 = findSecret(testCase2);

            System.out.println("Secret 1: " + secret1);
            System.out.println("Secret 2: " + secret2);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static BigInteger findSecret(JSONObject json) {
        JSONObject keys = json.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");

        List<BigInteger> xList = new ArrayList<>();
        List<BigInteger> yList = new ArrayList<>();

        // Read roots and decode y values
        for (String key : json.keySet()) {
            if (key.equals("keys")) continue;
            JSONObject point = json.getJSONObject(key);
            int base = Integer.parseInt(point.getString("base"));
            String value = point.getString("value");

            BigInteger y = new BigInteger(value, base);
            BigInteger x = new BigInteger(key);

            xList.add(x);
            yList.add(y);
        }

        // Use only the first k points to solve (degree m = k-1)
        BigInteger c = BigInteger.ZERO;
        for (int i = 0; i < k; i++) {
            BigInteger xi = xList.get(i);
            BigInteger yi = yList.get(i);

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger xj = xList.get(j);
                    numerator = numerator.multiply(BigInteger.ZERO.subtract(xj)); // (0 - xj)
                    denominator = denominator.multiply(xi.subtract(xj));
                }
            }

            c = c.add(yi.multiply(numerator).divide(denominator));
        }

        return c;
    }
}