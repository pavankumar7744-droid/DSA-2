import java.util.*;

public class CO5_Sorting {

    // ─── A: LSD Radix Sort ───────────────────────────────────────────────────
    static int[] radixSort(int[] arr, int d) {
        int[] current = arr.clone();
        int divisor = 1;
        System.out.printf("  Input: %s%n", Arrays.toString(current));
        for (int pass = 0; pass < d; pass++) {
            current = countingSortByDigit(current, divisor, pass + 1);
            divisor *= 10;
        }
        return current;
    }

    static int[] countingSortByDigit(int[] in, int divisor, int passNum) {
        int[] out   = new int[in.length];
        int[] count = new int[10];

        // Count digit occurrences
        for (int x : in) count[(x / divisor) % 10]++;

        // Convert to prefix sums
        for (int i = 1; i < 10; i++) count[i] += count[i - 1];

        // Place in REVERSE order (stability)
        for (int i = in.length - 1; i >= 0; i--) {
            int d = (in[i] / divisor) % 10;
            out[--count[d]] = in[i];
        }

        System.out.printf("  Pass %d (digit=%d): %s%n", passNum, divisor, Arrays.toString(out));
        return out;
    }

    static int digitAt(int n, int divisor) { return (n / divisor) % 10; }

    // ─── B: Bucket Sort ──────────────────────────────────────────────────────
    static int[] bucketSort(int[] arr, int maxVal, int k) {
        @SuppressWarnings("unchecked")
        List<Integer>[] buckets = new List[k];
        for (int i = 0; i < k; i++) buckets[i] = new ArrayList<>();

        int bucketWidth = (maxVal + k - 1) / k;

        // Distribute
        for (int x : arr) buckets[x / bucketWidth].add(x);

        System.out.println("  Bucket assignment:");
        for (int i = 0; i < k; i++) {
            int lo = i * bucketWidth, hi = lo + bucketWidth - 1;
            if (!buckets[i].isEmpty())
                System.out.printf("    b%d [%d-%d]: %s%n", i, lo, hi, buckets[i]);
        }

        // Sort each bucket
        for (List<Integer> bucket : buckets) Collections.sort(bucket);

        // Concatenate
        int[] out = new int[arr.length];
        int idx = 0;
        for (List<Integer> bucket : buckets)
            for (int x : bucket) out[idx++] = x;
        return out;
    }

    // ─── C: Dutch National Flag ───────────────────────────────────────────────
    // 0=SUCCESS, 1=PENDING, 2=FAILED
    static void dutchFlag(int[] arr) {
        int low = 0, mid = 0, high = arr.length - 1;
        String[] labels = {"S","P","F"};
        int step = 0;
        System.out.printf("  Step %-3s  low=%-2d mid=%-2d high=%-2d  arr=%s%n",
                "Init", low, mid, high, toStatusString(arr));

        while (mid <= high) {
            switch (arr[mid]) {
                case 0: // SUCCESS — swap with low, advance both
                    swap(arr, low++, mid++);
                    break;
                case 1: // PENDING — already in place
                    mid++;
                    break;
                case 2: // FAILED — swap with high, shrink high (don't advance mid!)
                    swap(arr, mid, high--);
                    break;
            }
            step++;
            System.out.printf("  Step %-3d  low=%-2d mid=%-2d high=%-2d  arr=%s%n",
                    step, low, mid, high, toStatusString(arr));
        }
    }

    static String toStatusString(int[] arr) {
        String[] map = {"S","P","F"};
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            sb.append(map[arr[i]]);
            if (i < arr.length - 1) sb.append(",");
        }
        return sb.append("]").toString();
    }

    static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    // ─── D: Quickselect ───────────────────────────────────────────────────────
    static int quickselect(int[] arr, int lo, int hi, int k) {
        if (lo == hi) return arr[lo];

        // Use first element as pivot for determinism in demo
        int pivotIdx = partitionLomuto(arr, lo, hi);
        int rank = pivotIdx - lo + 1;

        System.out.printf("  Partition pivot=%d at idx=%d, rank=%d, k=%d%n",
                arr[pivotIdx], pivotIdx, rank, k);

        if      (k == rank) return arr[pivotIdx];
        else if (k <  rank) return quickselect(arr, lo, pivotIdx - 1, k);
        else                return quickselect(arr, pivotIdx + 1, hi, k - rank);
    }

    static int partitionLomuto(int[] arr, int lo, int hi) {
        int pivot = arr[lo];
        int i = lo + 1;
        for (int j = lo + 1; j <= hi; j++)
            if (arr[j] < pivot) swap(arr, i++, j);
        swap(arr, lo, i - 1);
        return i - 1;
    }

    // ─── Complexity Comparison ───────────────────────────────────────────────
    static void printComplexityTable() {
        System.out.println("\n═══ Time Complexity Summary ═══");
        System.out.printf("  %-22s %-14s %-14s %-10s %-8s%n",
                "Algorithm","Average","Worst","Space","Stable?");
        System.out.println("  " + "─".repeat(72));
        Object[][] rows = {
            {"LSD Radix Sort",    "O(d*n)",    "O(d*n)",    "O(n+k)","Yes"},
            {"Bucket Sort",       "O(n+k)",    "O(n^2)",    "O(n+k)","Yes"},
            {"Counting Sort",     "O(n+k)",    "O(n+k)",    "O(n+k)","Yes"},
            {"Merge Sort",        "O(n log n)","O(n log n)","O(n)",  "Yes"},
            {"Timsort",           "O(n log n)","O(n)",      "O(n)",  "Yes"},
            {"Quicksort",         "O(n log n)","O(n^2)",    "O(log n)","No"},
            {"Quickselect",       "O(n)",      "O(n^2)",    "O(1)", "No"},
            {"Dutch National Flag","O(n)",     "O(n)",      "O(1)", "No"},
        };
        for (Object[] r : rows)
            System.out.printf("  %-22s %-14s %-14s %-10s %-8s%n", r[0],r[1],r[2],r[3],r[4]);
    }

    // ─── Main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║  CO5: Sorting Algorithms – Radix/Bucket/DNF/Quicksel ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");

        // ── A: LSD Radix Sort ─────────────────────────────────────────────────
        System.out.println("\n═══ A: Aadhaar UID – LSD Radix Sort (3-digit demo) ═══");
        int[] uids = {473, 152, 681, 247, 539, 826, 715, 304};
        int[] sorted = radixSort(uids, 3);
        System.out.println("  Sorted: " + Arrays.toString(sorted));
        System.out.println("  For n=1.4B, d=12: O(12 * 1.4*10^9) = 1.68*10^10 ops");
        System.out.println("  After sorting, de-duplication: single O(n) linear scan");

        // ── B: Bucket Sort ────────────────────────────────────────────────────
        System.out.println("\n═══ B: Reliance Jio CDR – Bucket Sort (10 buckets) ═══");
        int[] durations = {37, 12, 78, 25, 91, 4, 56, 8, 33, 67, 19, 45};
        System.out.println("  Input: " + Arrays.toString(durations));
        int[] bSorted = bucketSort(durations, 100, 10);
        System.out.println("  Sorted: " + Arrays.toString(bSorted));
        System.out.println("  Jio workload: 80% calls < 60s → use log-spaced buckets");

        // ── C: Dutch National Flag ────────────────────────────────────────────
        System.out.println("\n═══ C: IRCTC Tatkal – Dutch National Flag (3-way partition) ═══");
        // 0=SUCCESS, 1=PENDING, 2=FAILED
        // Original: [F,S,P,F,S,S,P,F,P,S,F,P] = [2,0,1,2,0,0,1,2,1,0,2,1]
        int[] bookings = {2, 0, 1, 2, 0, 0, 1, 2, 1, 0, 2, 1};
        System.out.println("  Input [S=0,P=1,F=2]: " + toStatusString(bookings));
        dutchFlag(bookings);
        System.out.println("  Final: " + toStatusString(bookings) + "  (S | P | F regions)");

        // ── D: Quickselect ────────────────────────────────────────────────────
        System.out.println("\n═══ D: Zomato ETA – Quickselect (find median) ═══");
        int[] etas = {37, 12, 28, 45, 19, 33, 22, 50, 15};
        int n = etas.length;
        int k = (n + 1) / 2; // median = 5th smallest for n=9
        System.out.println("  Input ETAs: " + Arrays.toString(etas));
        System.out.printf("  Finding k=%d (median of %d elements):%n", k, n);
        int median = quickselect(etas.clone(), 0, n - 1, k);
        System.out.println("  Median ETA = " + median + " minutes");
        System.out.println("  Expected O(n) = O(9) average; O(n^2) worst case");

        printComplexityTable();
    }
}
