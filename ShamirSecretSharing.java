import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShamirSecretSharing {

    static class Point {
        BigInteger x;
        BigInteger y;

        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static BigInteger convertToDecimal(String value, int base) {
        return new BigInteger(value, base);
    }

    public static String extractValue(String json, String key, String field) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\\{[^}]*\"" + field + "\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    public static int extractInt(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return 0;
    }

    public static BigInteger lagrangeInterpolation(List<Point> points) {
        BigInteger secret = BigInteger.ZERO;
        int k = points.size();

        for (int i = 0; i < k; i++) {
            BigInteger xi = points.get(i).x;
            BigInteger yi = points.get(i).y;

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger xj = points.get(j).x;
                    numerator = numerator.multiply(xj.negate());
                    denominator = denominator.multiply(xi.subtract(xj));
                }
            }

            BigInteger term = yi.multiply(numerator).divide(denominator);
            secret = secret.add(term);
        }

        return secret;
    }
    
    public static List<Point> parseInput(String jsonContent) {
        int n = extractInt(jsonContent, "n");
        int k = extractInt(jsonContent, "k");

        System.out.println("n (total roots): " + n);
        System.out.println("k (minimum roots needed): " + k);
        System.out.println();

        List<Point> points = new ArrayList<>();

        Pattern pointPattern = Pattern.compile("\"(\\d+)\"\\s*:\\s*\\{\\s*\"base\"\\s*:\\s*\"(\\d+)\"\\s*,\\s*\"value\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pointPattern.matcher(jsonContent);

        while (matcher.find()) {
            String keyStr = matcher.group(1);
            int base = Integer.parseInt(matcher.group(2));
            String value = matcher.group(3);

            BigInteger x = new BigInteger(keyStr);
            BigInteger y = convertToDecimal(value, base);

            points.add(new Point(x, y));
            System.out.println("Point (x=" + x + "): y=" + y + " (base " + base + ": " + value + ")");
        }

        points.sort((p1, p2) -> p1.x.compareTo(p2.x));

        System.out.println();
        System.out.println("Total points found: " + points.size());
        System.out.println();

        return points;
    }
    
    public static void solve(String jsonContent) {
        System.out.println("=".repeat(60));
        System.out.println("Shamir's Secret Sharing - Solution");
        System.out.println("=".repeat(60));
        System.out.println();

        List<Point> allPoints = parseInput(jsonContent);

        int k = extractInt(jsonContent, "k");

        if (allPoints.size() <= k) {
            BigInteger secret = lagrangeInterpolation(allPoints);
            System.out.println("=".repeat(60));
            System.out.println("SECRET (constant term c): " + secret);
            System.out.println("=".repeat(60));
            return;
        }

        System.out.println("Trying different combinations of " + k + " points...");
        System.out.println();

        List<List<Point>> combinations = getCombinations(allPoints, k);

        Map<BigInteger, Integer> secretFrequency = new HashMap<>();
        Map<BigInteger, List<Point>> secretToPoints = new HashMap<>();

        for (int i = 0; i < combinations.size(); i++) {
            List<Point> combo = combinations.get(i);
            BigInteger secret = lagrangeInterpolation(combo);

            if (secret.compareTo(BigInteger.ZERO) > 0) {
                secretFrequency.put(secret, secretFrequency.getOrDefault(secret, 0) + 1);
                if (!secretToPoints.containsKey(secret)) {
                    secretToPoints.put(secret, combo);
                }
            }
        }

        System.out.println();

        if (!secretFrequency.isEmpty()) {
            BigInteger mostCommonSecret = null;
            int maxFrequency = 0;

            for (Map.Entry<BigInteger, Integer> entry : secretFrequency.entrySet()) {
                if (entry.getValue() > maxFrequency) {
                    maxFrequency = entry.getValue();
                    mostCommonSecret = entry.getKey();
                }
            }

            System.out.println("Most common secret appears " + maxFrequency + " time(s)");
            System.out.println("Points used: ");
            for (Point p : secretToPoints.get(mostCommonSecret)) {
                System.out.println("  x=" + p.x + ", y=" + p.y);
            }
            System.out.println();

            System.out.println("=".repeat(60));
            System.out.println("SECRET (constant term c): " + mostCommonSecret);
            System.out.println("=".repeat(60));
        } else {
            List<Point> firstK = allPoints.subList(0, k);
            BigInteger secret = lagrangeInterpolation(firstK);
            System.out.println("=".repeat(60));
            System.out.println("SECRET (constant term c): " + secret);
            System.out.println("=".repeat(60));
        }
    }

    private static List<List<Point>> getCombinations(List<Point> points, int k) {
        List<List<Point>> result = new ArrayList<>();
        generateCombinations(points, k, 0, new ArrayList<>(), result);
        return result;
    }

    private static void generateCombinations(List<Point> points, int k, int start,
                                            List<Point> current, List<List<Point>> result) {
        if (current.size() == k) {
            result.add(new ArrayList<>(current));
            return;
        }

        for (int i = start; i < points.size(); i++) {
            current.add(points.get(i));
            generateCombinations(points, k, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }

    public static void main(String[] args) {
        System.out.println("\n### TEST CASE 1 ###\n");
        String testCase1 = """
        {
            "keys": {
                "n": 4,
                "k": 3
            },
            "1": {
                "base": "10",
                "value": "4"
            },
            "2": {
                "base": "2",
                "value": "111"
            },
            "3": {
                "base": "10",
                "value": "12"
            },
            "6": {
                "base": "4",
                "value": "213"
            }
        }
        """;
        solve(testCase1);

        System.out.println("\n\n");

        System.out.println("\n### TEST CASE 2 ###\n");
        String testCase2 = """
        {
            "keys": {
                "n": 10,
                "k": 7
            },
            "1": {
                "base": "6",
                "value": "13444211440455345511"
            },
            "2": {
                "base": "15",
                "value": "aed7015a346d635"
            },
            "3": {
                "base": "15",
                "value": "6aeeb69631c227c"
            },
            "4": {
                "base": "16",
                "value": "e1b5e05623d881f"
            },
            "5": {
                "base": "8",
                "value": "316034514573652620673"
            },
            "6": {
                "base": "3",
                "value": "2122212201122002221120200210011020220200"
            },
            "7": {
                "base": "3",
                "value": "20120221122211000100210021102001201112121"
            },
            "8": {
                "base": "6",
                "value": "20220554335330240002224253"
            },
            "9": {
                "base": "12",
                "value": "45153788322a1255483"
            },
            "10": {
                "base": "7",
                "value": "1101613130313526312514143"
            }
        }
        """;
        solve(testCase2);
    }
}

