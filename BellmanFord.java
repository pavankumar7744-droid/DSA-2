import java.util.*;

public class BellmanFord {

    static class Edge {
        int src, dest, weight;

        Edge(int s, int d, int w) {
            src = s;
            dest = d;
            weight = w;
        }
    }

    public static void main(String[] args) {

        String[] city = {"IND", "KOR", "MGR", "HSR", "BTM", "JPN", "EC"};
        int V = city.length;

        ArrayList<Edge> edges = new ArrayList<>();

        edges.add(new Edge(0, 1, 8));    // IND -> KOR
        edges.add(new Edge(0, 3, 5));    // IND -> HSR
        edges.add(new Edge(1, 2, 7));    // KOR -> MGR
        edges.add(new Edge(1, 4, -5));   // KOR -> BTM
        edges.add(new Edge(3, 4, 6));    // HSR -> BTM
        edges.add(new Edge(3, 5, -3));   // HSR -> JPN
        edges.add(new Edge(2, 4, 4));    // MGR -> BTM
        edges.add(new Edge(2, 6, 10));   // MGR -> EC
        edges.add(new Edge(4, 6, 8));    // BTM -> EC
        edges.add(new Edge(5, 6, 14));   // JPN -> EC

        int[] dist = new int[V];
        int[] parent = new int[V];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);

        dist[0] = 0;

        // Bellman-Ford Algorithm
        for (int i = 1; i < V; i++) {
            boolean updated = false;

            for (Edge e : edges) {
                if (dist[e.src] != Integer.MAX_VALUE &&
                        dist[e.src] + e.weight < dist[e.dest]) {

                    dist[e.dest] = dist[e.src] + e.weight;
                    parent[e.dest] = e.src;
                    updated = true;
                }
            }

            if (!updated)
                break;
        }

        // Negative Cycle Check
        boolean negativeCycle = false;

        for (Edge e : edges) {
            if (dist[e.src] != Integer.MAX_VALUE &&
                    dist[e.src] + e.weight < dist[e.dest]) {
                negativeCycle = true;
                break;
            }
        }

        if (negativeCycle) {
            System.out.println("Negative Cycle Detected!");
            return;
        }

        System.out.println("Shortest Distance from IND:");

        for (int i = 0; i < V; i++) {
            System.out.println(city[i] + " : " + dist[i]);
        }

        System.out.println("\nShortest Path:");

        Stack<String> path = new Stack<>();
        int current = 6; // EC

        while (current != -1) {
            path.push(city[current]);
            current = parent[current];
        }

        while (!path.isEmpty()) {
            System.out.print(path.pop());
            if (!path.isEmpty())
                System.out.print(" -> ");
        }

        System.out.println("\n\nTotal Cost = " + dist[6]);
    }
}