import java.util.*;

public class CO6_DynamicProgramming {

    // ─── A: Coin Change DP ───────────────────────────────────────────────────
    static int minCoins(int[] coins, int amount) {
        int[] dp     = new int[amount + 1];
        int[] choice = new int[amount + 1];
        Arrays.fill(dp, amount + 1);  // sentinel = impossible
        dp[0] = 0;

        for (int i = 1; i <= amount; i++)
            for (int c : coins)
                if (c <= i && dp[i - c] + 1 < dp[i]) {
                    dp[i]     = dp[i - c] + 1;
                    choice[i] = c;
                }

        System.out.printf("  dp[1..20]: ");
        for (int i = 1; i <= Math.min(20, amount); i++) System.out.printf("%d ", dp[i]);
        System.out.println("\n  ...");
        System.out.printf("  dp[%d] = %d%n", amount, dp[amount]);

        List<Integer> used = new ArrayList<>();
        int rem = amount;
        while (rem > 0) { used.add(choice[rem]); rem -= choice[rem]; }
        System.out.println("  Coins used: " + used);
        return dp[amount];
    }

    // ─── B: Subset Sum DP ────────────────────────────────────────────────────
    static boolean subsetSum(int[] items, int target) {
        int n = items.length;
        boolean[][] dp = new boolean[n + 1][target + 1];
        for (int i = 0; i <= n; i++) dp[i][0] = true;

        for (int i = 1; i <= n; i++)
            for (int s = 1; s <= target; s++) {
                dp[i][s] = dp[i - 1][s];
                if (items[i - 1] <= s)
                    dp[i][s] = dp[i][s] || dp[i - 1][s - items[i - 1]];
            }

        if (dp[n][target]) {
            // Back-trace
            List<Integer> subset = new ArrayList<>();
            int s = target;
            for (int i = n; i >= 1 && s > 0; i--) {
                if (!dp[i - 1][s]) {  // item i was included
                    subset.add(items[i - 1]);
                    s -= items[i - 1];
                }
            }
            System.out.println("  Subset found: " + subset +
                    " = " + subset.stream().mapToInt(Integer::intValue).sum());
        }
        return dp[n][target];
    }

    // Space-optimised 1D version
    static boolean subsetSum1D(int[] items, int target) {
        boolean[] dp = new boolean[target + 1];
        dp[0] = true;
        for (int item : items)
            for (int s = target; s >= item; s--)  // DOWNTO avoids double-counting
                dp[s] = dp[s] || dp[s - item];
        return dp[target];
    }

    // ─── C: Rod Cutting DP ───────────────────────────────────────────────────
    static int rodCutting(int[] price, int n) {
        int[] dp  = new int[n + 1];
        int[] cut = new int[n + 1];  // cut[i] = first cut size in optimal solution

        for (int i = 1; i <= n; i++) {
            int best = -1, bestCut = -1;
            for (int k = 1; k <= i; k++) {
                int candidate = price[k] + dp[i - k];
                if (candidate > best) { best = candidate; bestCut = k; }
            }
            dp[i]  = best;
            cut[i] = bestCut;
        }

        System.out.print("  dp[]: ");
        for (int i = 0; i <= n; i++) System.out.print(dp[i] + " ");
        System.out.println();

        // Reconstruct optimal cut sequence
        List<Integer> cuts = new ArrayList<>();
        int rem = n;
        while (rem > 0) { cuts.add(cut[rem]); rem -= cut[rem]; }
        System.out.println("  Optimal cuts: " + cuts + " → Revenue = " + dp[n]);
        return dp[n];
    }

    // ─── D: LCS DP ───────────────────────────────────────────────────────────
    static String lcs(String A, String B) {
        int m = A.length(), n = B.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++)
                if (A.charAt(i-1) == B.charAt(j-1)) dp[i][j] = dp[i-1][j-1] + 1;
                else                                 dp[i][j] = Math.max(dp[i-1][j], dp[i][j-1]);

        // Print table
        System.out.printf("  LCS table (A=%s, B=%s):%n", A, B);
        System.out.printf("  %3s", " ");
        for (char c : ("_" + B).toCharArray()) System.out.printf("%3c", c);
        System.out.println();
        for (int i = 0; i <= m; i++) {
            System.out.printf("  %3c", i == 0 ? '_' : A.charAt(i-1));
            for (int j = 0; j <= n; j++) System.out.printf("%3d", dp[i][j]);
            System.out.println();
        }

        // Back-trace
        StringBuilder sb = new StringBuilder();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (A.charAt(i-1) == B.charAt(j-1)) { sb.append(A.charAt(i-1)); i--; j--; }
            else if (dp[i-1][j] >= dp[i][j-1])  i--;
            else                                  j--;
        }
        return sb.reverse().toString();
    }

    // ─── E: Matrix Chain Multiplication DP ───────────────────────────────────
    static int matrixChainOrder(int[] p) {
        int n = p.length - 1;
        int[][] m = new int[n + 1][n + 1];
        int[][] s = new int[n + 1][n + 1];  // split points

        for (int len = 2; len <= n; len++) {
            for (int i = 1; i <= n - len + 1; i++) {
                int j = i + len - 1;
                m[i][j] = Integer.MAX_VALUE;
                for (int k = i; k < j; k++) {
                    int cost = m[i][k] + m[k+1][j] + p[i-1] * p[k] * p[j];
                    if (cost < m[i][j]) { m[i][j] = cost; s[i][j] = k; }
                }
            }
        }

        System.out.println("  Optimal parenthesisation: " + printParens(s, 1, n));
        System.out.println("  Minimum multiplications: " + m[1][n]);
        return m[1][n];
    }

    static String printParens(int[][] s, int i, int j) {
        if (i == j) return "M" + i;
        int k = s[i][j];
        return "(" + printParens(s, i, k) + " × " + printParens(s, k+1, j) + ")";
    }

    // ─── Main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║  CO6: Dynamic Programming – Coin/SubsetSum/Rod/LCS  ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");

        // ── A: Coin Change ────────────────────────────────────────────────────
        System.out.println("\n═══ A: RBI Vending Machine – Coin Change DP ═══");
        int[] coins  = {1, 2, 5, 10, 20};
        int amount   = 43;
        System.out.println("  Coins: " + Arrays.toString(coins) + "  Amount: Rs." + amount);
        int result   = minCoins(coins, amount);
        System.out.println("  Min coins = " + result);
        System.out.println("  (Greedy also gives 4 here: 20+20+2+1)");
        System.out.println("  Counter-example: coins={1,4,6}, amount=8:");
        System.out.println("    Greedy: 6+1+1=3 coins, DP optimal: 4+4=2 coins");

        // ── B: Subset Sum ─────────────────────────────────────────────────────
        System.out.println("\n═══ B: Indian 80C Tax – Subset Sum DP ═══");
        // Deductions in thousands for tractability (target=100K → use 100)
        int[] deductions = {50, 30, 25, 15, 12, 8, 5}; // in thousands
        int target = 100;
        System.out.println("  Deductions (Rs. '000): " + Arrays.toString(deductions));
        System.out.println("  Target: Rs." + target + ",000 (80C cap)");
        boolean found = subsetSum(deductions, target);
        System.out.println("  Subset exists: " + found);
        System.out.println("  1D optimised answer: " + subsetSum1D(deductions, target));
        System.out.println("  Time: O(n * T) = O(7 * 100) = O(700) — trivially fast");

        // ── C: Rod Cutting ────────────────────────────────────────────────────
        System.out.println("\n═══ C: Tata Steel – Rod Cutting DP ═══");
        int[] price = {0, 1, 5, 8, 9, 10, 17, 17, 20, 24, 30};
        System.out.println("  Price table: " + Arrays.toString(price));
        System.out.println("  Rod length: 10 feet");
        int revenue = rodCutting(price, 10);
        System.out.println("  Max revenue = Rs." + revenue);

        // ── D: LCS ────────────────────────────────────────────────────────────
        System.out.println("\n═══ D: Git Diff / Genome – LCS DP ═══");
        String A = "GENETIC", B = "GENOMIC";
        String result2 = lcs(A, B);
        System.out.printf("  LCS(\"%s\", \"%s\") = \"%s\" (length %d)%n",
                A, B, result2, result2.length());
        System.out.println("  Git diff: lines in LCS = unchanged; rest = insertions/deletions");

        // ── E: Matrix Chain ───────────────────────────────────────────────────
        System.out.println("\n═══ E: SQL Join Order – Matrix Chain Multiplication DP ═══");
        int[] p = {10, 30, 5, 60, 10, 20}; // M1=10x30, M2=30x5, M3=5x60, M4=60x10, M5=10x20
        System.out.println("  Dimensions p = " + Arrays.toString(p));
        matrixChainOrder(p);

        // ── Complexity ────────────────────────────────────────────────────────
        System.out.println("\n═══ Time Complexity Summary ═══");
        System.out.printf("  %-25s %-15s %-12s %-25s%n","Problem","Time","Space","Notes");
        System.out.println("  " + "─".repeat(80));
        Object[][] rows = {
            {"Coin Change",       "O(n * amount)",  "O(amount)",  "Pseudo-polynomial"},
            {"Subset Sum",        "O(n * T)",        "O(T) 1D opt","NP-Complete; DP for small T"},
            {"Rod Cutting",       "O(n^2)",          "O(n)",       "Unbounded knapsack variant"},
            {"LCS",               "O(m * n)",        "O(n) 1D opt","Git uses Myers O((m+n)*D)"},
            {"Matrix Chain Mult.","O(n^3)",          "O(n^2)",     "Interval DP; SQL join order"},
        };
        for (Object[] r : rows)
            System.out.printf("  %-25s %-15s %-12s %-25s%n",r[0],r[1],r[2],r[3]);
    }
}
