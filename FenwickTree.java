public class FenwickTree {

    static int[] bit;
    static int n;

    // Update Fenwick Tree
    static void update(int index, int value) {
        while (index <= n) {
            bit[index] += value;
            index += index & (-index);
        }
    }

    // Prefix Sum
    static int prefixSum(int index) {
        int sum = 0;
        while (index > 0) {
            sum += bit[index];
            index -= index & (-index);
        }
        return sum;
    }

    // Range Sum Query
    static int rangeSum(int left, int right) {
        return prefixSum(right) - prefixSum(left - 1);
    }

    public static void main(String[] args) {

        int[] spend = {
            1200, 800, 0, 2400, 1500,
            600, 0, 0, 3500, 0,
            1100, 950, 700, 0, 0
        };

        n = spend.length;
        bit = new int[n + 1];

        // Build Fenwick Tree
        for (int i = 0; i < n; i++) {
            update(i + 1, spend[i]);
        }

        int result = rangeSum(5, 12);

        System.out.println("Jan5-Jan12 = " + result);
    }
}