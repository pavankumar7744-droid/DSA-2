public class CargoKnapsack {

    public static void main(String[] args) {

        String[] item = {"A", "B", "C", "D", "E", "F", "G", "H"};

        int[] weight = {5, 8, 3, 10, 4, 6, 7, 2};

        int[] value = {40, 50, 20, 70, 30, 35, 45, 15};

        int capacity = 24;
        int n = item.length;

        int[][] dp = new int[n + 1][capacity + 1];

        // Build DP Table
        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= capacity; w++) {

                if (weight[i - 1] <= w) {
                    dp[i][w] = Math.max(
                            dp[i - 1][w],
                            value[i - 1] + dp[i - 1][w - weight[i - 1]]
                    );
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        System.out.println("Selected Cargo Consignments:");
        System.out.println();

        int w = capacity;
        int totalWeight = 0;

        for (int i = n; i > 0; i--) {

            if (dp[i][w] != dp[i - 1][w]) {

                System.out.println(
                        "Consignment " + item[i - 1] +
                        " -> Weight: " + weight[i - 1] +
                        " tons, Value: ₹" + value[i - 1] + "k"
                );

                totalWeight += weight[i - 1];
                w -= weight[i - 1];
            }
        }

        System.out.println();
        System.out.println("Final Manifest Utilization:");
        System.out.println("Total Manifest Weight Allocation: " + totalWeight + " / " + capacity + " tons");
        System.out.println("Total Manifest Financial Yield: ₹" + dp[n][capacity] + "k");
    }
}