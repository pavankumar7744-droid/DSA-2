import java.util.*;

public class CO4_ShortestPaths {

    static final int INF = Integer.MAX_VALUE / 2;

    // ─── Edge ─────────────────────────────────────────────────────────────────
    static class Edge {
        int to, weight;
        Edge(int t, int w) { to = t; weight = w; }
    }

    // ─── A: Dijkstra with Path Reconstruction ────────────────────────────────
    static int[] dijkstra(int n, List<List<Edge>> adj, int source, int[] parent) {
        int[] dist = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[source] = 0;

        // Min-heap: {dist, node}
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, source});

        System.out.printf("  %-10s %-10s %-20s%n", "Extract", "Dist", "Relax");
        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int d = top[0], u = top[1];
            if (d > dist[u]) continue;  // stale skip

            for (Edge e : adj.get(u)) {
                int nd = dist[u] + e.weight;
                if (nd < dist[e.to]) {
                    System.out.printf("  %-10d %-10d Relax(%d→%d, %d)%n", u, d, u, e.to, nd);
                    dist[e.to] = nd;
                    parent[e.to] = u;
                    pq.offer(new int[]{nd, e.to});
                }
            }
        }
        return dist;
    }

    static List<Integer> reconstructPath(int[] parent, int target) {
        LinkedList<Integer> path = new LinkedList<>();
        for (int v = target; v != -1; v = parent[v]) path.addFirst(v);
        return path;
    }

    // ─── B: Floyd-Warshall ────────────────────────────────────────────────────
    static int[][] floydWarshall(int n, int[][] w, int[][] next) {
        int[][] dp = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dp[i][j]   = w[i][j];
                next[i][j] = (w[i][j] < INF && i != j) ? j : -1;
            }
        }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (dp[i][k] < INF && dp[k][j] < INF && dp[i][k] + dp[k][j] < dp[i][j]) {
                        dp[i][j]   = dp[i][k] + dp[k][j];
                        next[i][j] = next[i][k];
                    }
        return dp;
    }

    static String fwPath(int[][] next, String[] names, int i, int j) {
        if (next[i][j] == -1) return "NO PATH";
        StringBuilder sb = new StringBuilder(names[i]);
        while (i != j) { i = next[i][j]; sb.append("→").append(names[i]); }
        return sb.toString();
    }

    // ─── C: Johnson's Algorithm ───────────────────────────────────────────────
    static class JohnsonEdge {
        int from, to, weight;
        JohnsonEdge(int f, int t, int w) { from=f; to=t; weight=w; }
    }

    static int[][] johnson(int n, List<JohnsonEdge> edges) {
        // Step 1: Add virtual source q at index n
        List<JohnsonEdge> aug = new ArrayList<>(edges);
        for (int i = 0; i < n; i++) aug.add(new JohnsonEdge(n, i, 0));

        // Step 2: Bellman-Ford from q
        int[] h = new int[n + 1];
        Arrays.fill(h, INF); h[n] = 0;
        for (int iter = 0; iter < n; iter++)
            for (JohnsonEdge e : aug)
                if (h[e.from] < INF && h[e.from] + e.weight < h[e.to])
                    h[e.to] = h[e.from] + e.weight;

        System.out.println("  Bellman-Ford h[] values from virtual source q:");
        for (int i = 0; i < n; i++)
            System.out.printf("    h(c%d) = %d%n", i+1, h[i]);

        // Step 3: Reweight edges
        System.out.println("  Reweighted edges (w' = w + h[u] - h[v], all >= 0):");
        List<List<Edge>> reweightedAdj = new ArrayList<>();
        for (int i = 0; i < n; i++) reweightedAdj.add(new ArrayList<>());
        for (JohnsonEdge e : edges) {
            int newW = e.weight + h[e.from] - h[e.to];
            System.out.printf("    c%d→c%d : %d + %d - %d = %d%n",
                    e.from+1, e.to+1, e.weight, h[e.from], h[e.to], newW);
            reweightedAdj.get(e.from).add(new Edge(e.to, newW));
        }

        // Step 4: Dijkstra V times; un-reweight
        int[][] dist = new int[n][n];
        for (int u = 0; u < n; u++) {
            int[] parent = new int[n];
            int[] d = dijkstra(n, reweightedAdj, u, parent);
            for (int v = 0; v < n; v++)
                dist[u][v] = (d[v] >= INF) ? INF : d[v] - h[u] + h[v];
        }
        return dist;
    }

    // ─── Main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║  CO4: Shortest Paths – Dijkstra / FW / Johnson's    ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");

        // ── A: Hyderabad Metro Dijkstra ───────────────────────────────────────
        System.out.println("\n═══ A: Hyderabad Metro – Dijkstra with Transfer Penalty ═══");
        // Nodes: 0=LBN, 1=AMP, 2=BGP, 3=KKP, 4=HTC, 5=MHM, 6=SCB
        String[] metro = {"LBN","AMP","BGP","KKP","HTC","MHM","SCB"};
        int n = metro.length;
        List<List<Edge>> metroAdj = new ArrayList<>();
        for (int i = 0; i < n; i++) metroAdj.add(new ArrayList<>());
        // Red line: LBN-AMP(8), AMP-MHM(10), AMP-SCB(15) — undirected
        int[][] metroEdges = {{0,1,8},{1,5,10},{1,6,15},{1,2,6},{2,3,7},{3,4,9},{1,3,12}};
        for (int[] e : metroEdges) {
            metroAdj.get(e[0]).add(new Edge(e[1], e[2]));
            metroAdj.get(e[1]).add(new Edge(e[0], e[2]));
        }

        System.out.println("  Finding shortest time LBN → HTC (no transfer penalty):");
        int[] parent = new int[n];
        int[] dist   = dijkstra(n, metroAdj, 0, parent);
        List<Integer> path = reconstructPath(parent, 4);
        System.out.print("  Path: ");
        path.forEach(v -> System.out.print(metro[v] + " → "));
        System.out.println("END  | Total: " + dist[4] + " min");

        // ── B: Mumbai Dabbawalla Floyd-Warshall ───────────────────────────────
        System.out.println("\n═══ B: Mumbai Dabbawalla – Floyd-Warshall All-Pairs ═══");
        String[] hubs = {"CHC","DDR","KRL","GTR","VKR","TNE"};
        int V = 6;
        int[][] w = new int[V][V];
        for (int[] row : w) Arrays.fill(row, INF);
        for (int i = 0; i < V; i++) w[i][i] = 0;
        // Edges (undirected): CHC-DDR=10, DDR-KRL=15, KRL-GTR=8, GTR-VKR=18,
        //                     VKR-TNE=12, KRL-VKR=5, DDR-GTR=7, VKR-CHC=9, GTR-TNE=6
        int[][] fwEdges = {{0,1,10},{1,2,15},{2,3,8},{3,4,18},{4,5,12},{2,4,5},{1,3,7},{4,0,9},{3,5,6}};
        for (int[] e : fwEdges) { w[e[0]][e[1]]=e[2]; w[e[1]][e[0]]=e[2]; }

        int[][] next = new int[V][V];
        int[][] fwDist = floydWarshall(V, w, next);

        System.out.println("  All-Pairs Shortest Distance Matrix (minutes):");
        System.out.printf("  %5s", "");
        for (String h : hubs) System.out.printf("%5s", h);
        System.out.println();
        for (int i = 0; i < V; i++) {
            System.out.printf("  %5s", hubs[i]);
            for (int j = 0; j < V; j++)
                System.out.printf("%5s", fwDist[i][j] >= INF ? "INF" : fwDist[i][j]);
            System.out.println();
        }
        System.out.println("  CHC→TNE shortest path: " + fwPath(next, hubs, 0, 5) + " (" + fwDist[0][5] + " min)");

        // ── C: OLX Johnson's Algorithm ────────────────────────────────────────
        System.out.println("\n═══ C: OLX Category Graph – Johnson's Algorithm ═══");
        // 5 vertices, 7 directed edges including 2 negative
        List<JohnsonEdge> olxEdges = Arrays.asList(
            new JohnsonEdge(0,1,4),  // c1→c2
            new JohnsonEdge(0,2,8),  // c1→c3
            new JohnsonEdge(1,2,-3), // c2→c3 (discount edge!)
            new JohnsonEdge(1,3,5),  // c2→c4
            new JohnsonEdge(2,4,2),  // c3→c5
            new JohnsonEdge(3,2,6),  // c4→c3
            new JohnsonEdge(4,3,-2)  // c5→c4 (discount edge!)
        );

        System.out.println("  Running Dijkstra for Johnson's reweighted graph:");
        int[][] jDist = johnson(5, olxEdges);
        String[] cats = {"c1","c2","c3","c4","c5"};
        System.out.println("  Final All-Pairs Distances:");
        System.out.printf("  %5s", "");
        for (String c : cats) System.out.printf("%5s", c);
        System.out.println();
        for (int i = 0; i < 5; i++) {
            System.out.printf("  %5s", cats[i]);
            for (int j = 0; j < 5; j++)
                System.out.printf("%5s", jDist[i][j] >= INF ? "INF" : jDist[i][j]);
            System.out.println();
        }

        // ── Complexity ────────────────────────────────────────────────────────
        System.out.println("\n═══ Time Complexity Summary ═══");
        System.out.println("  Dijkstra (binary heap) : O((V+E) log V)");
        System.out.println("  Floyd-Warshall         : O(V^3) — query in O(1) after setup");
        System.out.println("  Johnson's              : O(V^2 log V + VE) — sparse graphs");
        System.out.println("  Dabbawalla (V=6,E=9)   : FW O(216), query O(1) — FW wins");
        System.out.println("  OLX (V=5000)           : Johnson's O(V^2 log V) vs FW O(V^3)");
    }
}
