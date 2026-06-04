import java.util.*;

public class CO1_AVLTree_Spotify {

    // ─── AVL Node ─────────────────────────────────────────────────────────────
    static class AVLNode {
        long timestamp;   // key: larger = more recent
        String trackId;
        int height;
        AVLNode left, right;

        AVLNode(long ts, String id) {
            this.timestamp = ts;
            this.trackId   = id;
            this.height    = 1;
        }
    }

    // ─── AVL Tree ─────────────────────────────────────────────────────────────
    static class AVLTree {
        AVLNode root;

        int height(AVLNode n)       { return n == null ? 0 : n.height; }
        int balanceFactor(AVLNode n){ return n == null ? 0 : height(n.left) - height(n.right); }

        void updateHeight(AVLNode n) {
            n.height = 1 + Math.max(height(n.left), height(n.right));
        }

        // LL Case → Right Rotation
        AVLNode rotateRight(AVLNode y) {
            AVLNode x  = y.left;
            AVLNode T2 = x.right;
            x.right = y;
            y.left  = T2;
            updateHeight(y);
            updateHeight(x);
            System.out.printf("  [LL Rotation] pivot=%d%n", y.timestamp);
            return x;
        }

        // RR Case → Left Rotation
        AVLNode rotateLeft(AVLNode x) {
            AVLNode y  = x.right;
            AVLNode T2 = y.left;
            y.left  = x;
            x.right = T2;
            updateHeight(x);
            updateHeight(y);
            System.out.printf("  [RR Rotation] pivot=%d%n", x.timestamp);
            return y;
        }

        // ─── Insert ───────────────────────────────────────────────────────────
        AVLNode insert(AVLNode node, long ts, String trackId) {
            // 1. Standard BST insert (larger ts → left for descending order)
            if (node == null) return new AVLNode(ts, trackId);
            if      (ts > node.timestamp) node.left  = insert(node.left,  ts, trackId);
            else if (ts < node.timestamp) node.right = insert(node.right, ts, trackId);
            else return node; // duplicate timestamp

            // 2. Update height
            updateHeight(node);

            // 3. Get balance factor and rebalance
            int bf = balanceFactor(node);

            // LL Case
            if (bf > 1 && ts > node.left.timestamp)
                return rotateRight(node);
            // RR Case
            if (bf < -1 && ts < node.right.timestamp)
                return rotateLeft(node);
            // LR Case
            if (bf > 1 && ts < node.left.timestamp) {
                node.left = rotateLeft(node.left);
                return rotateRight(node);
            }
            // RL Case
            if (bf < -1 && ts > node.right.timestamp) {
                node.right = rotateRight(node.right);
                return rotateLeft(node);
            }
            return node;
        }

        void insert(long ts, String trackId) {
            root = insert(root, ts, trackId);
        }

        // ─── Find minimum node (oldest / smallest timestamp) ──────────────────
        AVLNode minNode(AVLNode node) {
            while (node.left != null) node = node.left;
            return node;
        }

        // ─── Delete ───────────────────────────────────────────────────────────
        AVLNode delete(AVLNode node, long ts) {
            if (node == null) return null;
            if      (ts > node.timestamp) node.left  = delete(node.left,  ts);
            else if (ts < node.timestamp) node.right = delete(node.right, ts);
            else {
                if (node.left == null || node.right == null)
                    return (node.left != null) ? node.left : node.right;
                AVLNode successor = minNode(node.right);
                node.timestamp = successor.timestamp;
                node.trackId   = successor.trackId;
                node.right     = delete(node.right, successor.timestamp);
            }
            updateHeight(node);
            int bf = balanceFactor(node);
            if (bf > 1  && balanceFactor(node.left)  >= 0) return rotateRight(node);
            if (bf > 1  && balanceFactor(node.left)  <  0) { node.left = rotateLeft(node.left);  return rotateRight(node); }
            if (bf < -1 && balanceFactor(node.right) <= 0) return rotateLeft(node);
            if (bf < -1 && balanceFactor(node.right) >  0) { node.right = rotateRight(node.right); return rotateLeft(node); }
            return node;
        }

        void delete(long ts) { root = delete(root, ts); }

        // ─── Top-K Descending (most recent first = in-order on descending BST) ─
        void topKDescending(AVLNode node, int k, List<String> result) {
            if (node == null || result.size() >= k) return;
            topKDescending(node.left, k, result);        // larger timestamps first
            if (result.size() < k) result.add(node.trackId + " [ts=" + node.timestamp + "]");
            topKDescending(node.right, k, result);
        }

        List<String> topK(int k) {
            List<String> result = new ArrayList<>();
            topKDescending(root, k, result);
            return result;
        }

        // ─── Print tree structure ─────────────────────────────────────────────
        void printTree(AVLNode node, String prefix, boolean isLeft) {
            if (node == null) return;
            System.out.println(prefix + (isLeft ? "├── " : "└── ")
                    + node.timestamp + " (h=" + node.height + ", bf=" + balanceFactor(node) + ")");
            printTree(node.left,  prefix + (isLeft ? "│   " : "    "), true);
            printTree(node.right, prefix + (isLeft ? "│   " : "    "), false);
        }

        void printTree() {
            if (root == null) { System.out.println("(empty)"); return; }
            System.out.println(root.timestamp + " (h=" + root.height + ", bf=" + balanceFactor(root) + ")");
            printTree(root.left,  "", true);
            printTree(root.right, "", false);
        }
    }

    // ─── Main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║  CO1: Spotify Recently Played – AVL Tree Demo    ║");
        System.out.println("╚══════════════════════════════════════════════════╝\n");

        AVLTree tree = new AVLTree();

        // Simulate 10 play events (timestamps = epoch seconds)
        long[] timestamps = {32400, 28800, 25200, 39600, 21600, 43200, 18000, 46800, 14400, 50400};
        String[] tracks   = {"Shape of You","Blinding Lights","Levitating","Peaches",
                             "Good 4 U","Montero","Stay","Leave the Door Open",
                             "Dynamite","Butter"};

        System.out.println("── Inserting 10 play events ──");
        for (int i = 0; i < timestamps.length; i++) {
            System.out.printf("Insert: %-20s ts=%d%n", tracks[i], timestamps[i]);
            tree.insert(timestamps[i], tracks[i]);
        }

        System.out.println("\n── Final AVL Tree (timestamp keys, descending BST) ──");
        tree.printTree();

        System.out.println("\n── Top 5 Recently Played Tracks ──");
        List<String> top5 = tree.topK(5);
        for (int i = 0; i < top5.size(); i++)
            System.out.printf("  %d. %s%n", i + 1, top5.get(i));

        System.out.println("\n── Delete oldest track (ts=14400) ──");
        tree.delete(14400);
        tree.printTree();

        System.out.println("\n── Time Complexity Summary ──");
        System.out.println("  Insert  : O(log n)      [AVL rebalance after insert]");
        System.out.println("  Delete  : O(log n)      [AVL rebalance after delete]");
        System.out.println("  Top-K   : O(log n + k)  [In-order traversal with early stop]");
        System.out.println("  Height  : ≤ 1.44 log₂(n) guaranteed");
        System.out.printf("  Tree height for n=10: %d (theoretical max=%.1f)%n",
                tree.root.height, 1.44 * Math.log(10) / Math.log(2));
    }
}
