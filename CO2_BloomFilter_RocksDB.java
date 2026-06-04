import java.util.*;

public class CO2_BloomFilter_RocksDB {

    // ─── Bloom Filter ─────────────────────────────────────────────────────────
    static class BloomFilter {
        private final BitSet bitArray;
        private final int m;   // bit array size
        private final int k;   // number of hash functions
        private int insertCount = 0;

        BloomFilter(int m, int k) {
            this.m = m;
            this.k = k;
            this.bitArray = new BitSet(m);
        }

        // Double-hashing technique: h_i(x) = (h1(x) + i * h2(x)) mod m
        private int hash(String key, int seed) {
            int h1 = key.hashCode();
            int h2 = (key.hashCode() >>> 16) ^ (int) (seed * 2654435761L);
            return Math.abs((h1 + seed * h2) % m);
        }

        void insert(String key) {
            for (int i = 0; i < k; i++)
                bitArray.set(hash(key, i));
            insertCount++;
        }

        // Returns false  → key DEFINITELY NOT PRESENT (no false negatives)
        // Returns true   → key MAYBE PRESENT (possible false positive)
        boolean mightContain(String key) {
            for (int i = 0; i < k; i++)
                if (!bitArray.get(hash(key, i))) return false;
            return true;
        }

        double theoreticalFPR() {
            return Math.pow(1 - Math.exp(-1.0 * k * insertCount / m), k);
        }

        int bitsSet() { return bitArray.cardinality(); }
    }

    // ─── SSTable (simplified, uses Bloom Filter + TreeMap as sorted index) ───
    static class SSTable {
        private final BloomFilter bloomFilter;
        private final TreeMap<String, String> data = new TreeMap<>();
        private int diskReadsAvoided = 0;
        private int diskReadsHit     = 0;

        SSTable(int expectedKeys) {
            // Optimal: m = 10*n bits, k = 7
            this.bloomFilter = new BloomFilter(expectedKeys * 10, 7);
        }

        void put(String key, String value) {
            bloomFilter.insert(key);
            data.put(key, value);
        }

        String get(String key) {
            if (!bloomFilter.mightContain(key)) {
                diskReadsAvoided++;
                return null; // Definitely not here — skip disk I/O
            }
            diskReadsHit++;
            return data.get(key); // May be null (false positive) or real value
        }

        void printStats() {
            System.out.printf("  Keys stored         : %d%n", data.size());
            System.out.printf("  Bits set in filter  : %d / %d (%.1f%%)%n",
                    bloomFilter.bitsSet(), bloomFilter.m,
                    100.0 * bloomFilter.bitsSet() / bloomFilter.m);
            System.out.printf("  Theoretical FPR     : %.4f%%%n", bloomFilter.theoreticalFPR() * 100);
            System.out.printf("  Disk reads avoided  : %d%n", diskReadsAvoided);
            System.out.printf("  Disk reads hit      : %d%n", diskReadsHit);
            System.out.printf("  I/O savings         : %.1f%%%n",
                    diskReadsAvoided == 0 && diskReadsHit == 0 ? 0 :
                    100.0 * diskReadsAvoided / (diskReadsAvoided + diskReadsHit));
        }
    }

    // ─── LSM Tree (simplified — 1 MemTable + multiple SSTables) ─────────────
    static class LSMTree {
        private final Map<String, String> memTable = new LinkedHashMap<>();
        private final List<SSTable>       ssTables = new ArrayList<>();
        private static final int MEM_TABLE_CAPACITY = 5;

        void put(String key, String value) {
            memTable.put(key, value);
            if (memTable.size() >= MEM_TABLE_CAPACITY) flush();
        }

        void flush() {
            System.out.println("  [LSM] Flushing MemTable → new SSTable");
            SSTable st = new SSTable(memTable.size());
            memTable.forEach(st::put);
            ssTables.add(st);
            memTable.clear();
        }

        String get(String key) {
            // Check MemTable first
            if (memTable.containsKey(key)) return memTable.get(key);
            // Check SSTables newest-first; bloom filter guards each
            for (int i = ssTables.size() - 1; i >= 0; i--) {
                String v = ssTables.get(i).get(key);
                if (v != null) return v;
            }
            return null;
        }

        void printStats() {
            System.out.printf("  SSTables created    : %d%n", ssTables.size());
            ssTables.forEach(SSTable::printStats);
        }
    }

    // ─── FPR Calculator ───────────────────────────────────────────────────────
    static double computeFPR(int n, int m, int k) {
        return Math.pow(1 - Math.exp(-1.0 * k * n / m), k);
    }

    static int optimalK(int n, int m) {
        return (int) Math.round((double) m / n * Math.log(2));
    }

    // ─── Main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║  CO2: RocksDB SSTable Bloom Filter Demo              ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        // ── Part 1: FPR analysis ──────────────────────────────────────────────
        System.out.println("── Part 1: FPR Analysis (n=1M, m=10M, k=7) ──");
        int n = 1_000_000, m = 10_000_000, k = 7;
        System.out.printf("  FPR = (1 - e^(-kn/m))^k = %.4f%% (%.6f)%n",
                computeFPR(n, m, k) * 100, computeFPR(n, m, k));
        System.out.printf("  Optimal k for n=%d, m=%d : k = %d%n", n, m, optimalK(n, m));
        System.out.println();

        // ── Part 2: Bloom Filter demo ─────────────────────────────────────────
        System.out.println("── Part 2: Bloom Filter on SSTable ──");
        SSTable ssTable = new SSTable(10);
        String[] existingKeys = {"user:1001","user:1002","user:1003","user:1004","user:1005"};
        for (String key : existingKeys)
            ssTable.put(key, "data_" + key);

        System.out.println("  Querying existing keys:");
        for (String key : existingKeys)
            System.out.printf("    get(%s) → %s%n", key, ssTable.get(key));

        System.out.println("  Querying absent keys:");
        String[] absentKeys = {"user:9999","user:8888","user:7777","user:6666","user:5555"};
        for (String key : absentKeys)
            System.out.printf("    get(%s) → %s%n", key,
                    ssTable.get(key) == null ? "NOT FOUND (disk I/O saved)" : ssTable.get(key));

        System.out.println("\n  SSTable Stats:");
        ssTable.printStats();

        // ── Part 3: LSM Tree simulation ───────────────────────────────────────
        System.out.println("\n── Part 3: LSM Tree Write + Read Path ──");
        LSMTree lsm = new LSMTree();
        for (int i = 1; i <= 12; i++) lsm.put("key:" + i, "value:" + i);
        System.out.println("  Read key:3  → " + lsm.get("key:3"));
        System.out.println("  Read key:9  → " + lsm.get("key:9"));
        System.out.println("  Read key:99 → " + lsm.get("key:99"));

        // ── Part 4: Complexity summary ────────────────────────────────────────
        System.out.println("\n── Time Complexity Summary ──");
        System.out.println("  Bloom Insert         : O(k) = O(1) for fixed k");
        System.out.println("  Bloom Query          : O(k) = O(1) for fixed k");
        System.out.println("  SSTable lookup (hit) : O(k) + O(log n) B-tree lookup");
        System.out.println("  SSTable lookup (miss): O(k) — disk I/O avoided entirely");
        System.out.println("  False-positive rate  : ~0.82% for n=1M, m=10M, k=7");
        System.out.println("  Space per SSTable    : m bits = 10M bits = 1.25 MB");
    }
}
