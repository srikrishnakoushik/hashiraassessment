// import java.io.FileReader;
// import java.io.IOException;
import java.io.*;
import java.math.BigInteger;
// import java.util.ArrayList;
// import java.util.Collections;
// import java.util.List;
import java.util.*;
// import org.json.JSONObject;
// import org.json.JSONTokener;
import org.json.*;

class Point {
    BigInteger x;
    BigInteger y;

    public Point(BigInteger x, BigInteger y) {
        this.x = x;
        this.y = y;
    }
}

public class SecretFinder {

    /**
     * Converts a value in a given base (as a string) to a BigInteger.
     */
    private static BigInteger decodeValue(String baseStr, String valueStr) {
        return new BigInteger(valueStr, Integer.parseInt(baseStr));
    }

    /**
     * Uses Lagrange interpolation to compute the constant term f(0).
     * All calculations are performed using BigInteger for precision.
     */
    private static BigInteger lagrangeInterpolationConstantTerm(List<Point> points) {
        BigInteger secret = BigInteger.ZERO;
        int k = points.size();

        for (int i = 0; i < k; i++) {
            Point p_i = points.get(i);
            BigInteger xi = p_i.x;
            BigInteger yi = p_i.y;
            
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    Point p_j = points.get(j);
                    BigInteger xj = p_j.x;
                    numerator = numerator.multiply(xj.negate());
                    denominator = denominator.multiply(xi.subtract(xj));
                }
            }
            
            // The formula is y_i * (product of -x_j) / (product of x_i - x_j)
            // To prevent floating-point issues, we perform the multiplication first
            // and then a single division.
            BigInteger term = yi.multiply(numerator).divide(denominator);
            secret = secret.add(term);
        }
        return secret;
    }

    /**
     * Reads and parses a JSON file to find the secret.
     */
    public static BigInteger findSecretFromJsonFile(String filename) throws IOException {
        FileReader reader = new FileReader(filename);
        JSONObject data = new JSONObject(new JSONTokener(reader));
        reader.close();

        int k = data.getJSONObject("keys").getInt("k");
        System.out.println("k: " + k);

        List<Point> points = new ArrayList<>();
        List<String> sortedKeys = new ArrayList<>(data.keySet());
        
        // Sort keys to process points in numerical order of x
        Collections.sort(sortedKeys, (key1, key2) -> {
            if (key1.equals("keys")) return 1;
            if (key2.equals("keys")) return -1;
            return Integer.compare(Integer.parseInt(key1), Integer.parseInt(key2));
        });

        int count = 0;
        for (String key : sortedKeys) {
            if (key.equals("keys")) {
                continue;
            }
            if (count == k) {
                break;
            }

            JSONObject pointData = data.getJSONObject(key);
            BigInteger x = new BigInteger(key);
            String baseStr = pointData.getString("base");
            String encodedVal = pointData.getString("value");
            BigInteger y = decodeValue(baseStr, encodedVal);

            points.add(new Point(x, y));
            count++;
        }

        return lagrangeInterpolationConstantTerm(points);
    }

    public static void main(String[] args) {
        try {
            // Assume input1.json and input2.json are in the same directory
            BigInteger secret1 = findSecretFromJsonFile("input1.json");
            System.out.println("Secret 1: " + secret1);

            BigInteger secret2 = findSecretFromJsonFile("input2.json");
            System.out.println("Secret 2: " + secret2);
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}


