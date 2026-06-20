import java.util.PriorityQueue;

public class KWayMerge {

    static class Node implements Comparable<Node> {
        int value;
        int row;
        int col;

        Node(int value, int row, int col) {
            this.value = value;
            this.row = row;
            this.col = col;
        }

        @Override
        public int compareTo(Node other) {
            return this.value - other.value;
        }
    }

    public static void main(String[] args) {

        int[][] chunks = {
                {10, 25, 47, 89},
                {12, 30, 51, 75},
                {8, 19, 41, 92},
                {15, 33, 60, 80},
                {22, 38, 55, 88},
                {11, 28, 49, 85}
        };

        PriorityQueue<Node> minHeap = new PriorityQueue<>();

        // Insert first element of each chunk
        for (int i = 0; i < chunks.length; i++) {
            minHeap.add(new Node(chunks[i][0], i, 0));
        }

        System.out.println("Merged Sorted Output:");

        while (!minHeap.isEmpty()) {

            Node current = minHeap.poll();

            System.out.print(current.value + " ");

            if (current.col + 1 < chunks[current.row].length) {
                minHeap.add(new Node(
                        chunks[current.row][current.col + 1],
                        current.row,
                        current.col + 1));
            }
        }

        System.out.println();
    }
}