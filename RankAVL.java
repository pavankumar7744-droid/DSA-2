public class RankAVL {

    static class Node {
        int key, height, size;
        Node left, right;

        Node(int key) {
            this.key = key;
            height = 1;
            size = 1;
        }
    }

    static int height(Node n) {
        return (n == null) ? 0 : n.height;
    }

    static int size(Node n) {
        return (n == null) ? 0 : n.size;
    }

    static void update(Node n) {
        if (n != null) {
            n.height = 1 + Math.max(height(n.left), height(n.right));
            n.size = 1 + size(n.left) + size(n.right);
        }
    }

    static int balance(Node n) {
        return (n == null) ? 0 : height(n.left) - height(n.right);
    }

    static Node rightRotate(Node y) {
        Node x = y.left;
        Node t = x.right;

        x.right = y;
        y.left = t;

        update(y);
        update(x);

        return x;
    }

    static Node leftRotate(Node x) {
        Node y = x.right;
        Node t = y.left;

        y.left = x;
        x.right = t;

        update(x);
        update(y);

        return y;
    }

    static Node insert(Node root, int key) {

        if (root == null)
            return new Node(key);

        if (key < root.key)
            root.left = insert(root.left, key);
        else if (key > root.key)
            root.right = insert(root.right, key);
        else
            return root;

        update(root);

        int bf = balance(root);

        if (bf > 1 && key < root.left.key)
            return rightRotate(root);

        if (bf < -1 && key > root.right.key)
            return leftRotate(root);

        if (bf > 1 && key > root.left.key) {
            root.left = leftRotate(root.left);
            return rightRotate(root);
        }

        if (bf < -1 && key < root.right.key) {
            root.right = rightRotate(root.right);
            return leftRotate(root);
        }

        return root;
    }

    static void inorder(Node root) {
        if (root != null) {
            inorder(root.left);
            System.out.print(root.key + "[" + root.size + "] ");
            inorder(root.right);
        }
    }

    public static void main(String[] args) {

        int[] scores = {
                820, 540, 910, 770, 880,
                460, 990, 600, 730, 950, 510
        };

        Node root = null;

        for (int x : scores)
            root = insert(root, x);

        inorder(root);
    }
}