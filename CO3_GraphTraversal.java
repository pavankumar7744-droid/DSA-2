import java.util.*;

public class CO3_GraphTraversal {

    // ─── Generic Directed Graph ───────────────────────────────────────────────
    static class Graph {
        final int V;
        final Map<Integer, List<Integer>> adj = new HashMap<>();
        final Map<Integer, String>        labels = new HashMap<>();

        Graph(int v) {
            this.V = v;
            for (int i = 0; i < v; i++) adj.put(i, new ArrayList<>());
        }

        void addEdge(int u, int v) { adj.get(u).add(v); }

        void label(int id, String name) { labels.put(id, name); }

        String name(int id) { return labels.getOrDefault(id, String.valueOf(id)); }
    }

    // ─── A: DFS – Downstream Service Discovery ────────────────────────────────
    static class DFS {
        private final Graph g;
        private final boolean[] visited;
        private final List<Integer> visitOrder  = new ArrayList<>();
        private final List<Integer> finishOrder = new ArrayList<>();

        DFS(Graph g) {
            this.g = g;
            this.visited = new boolean[g.V];
        }

        void run(int start) {
            System.out.println("\n  DFS from: " + g.name(start));
            dfs(start, 0);
        }

        private void dfs(int u, int depth) {
            visited[u] = true;
            visitOrder.add(u);
            System.out.printf("  %sEnter: %s%n", "  ".repeat(depth), g.name(u));

            List<Integer> neighbours = new ArrayList<>(g.adj.get(u));
            Collections.sort(neighbours); // alphabetical (by id here)
            for (int v : neighbours)
                if (!visited[v]) dfs(v, depth + 1);

            finishOrder.add(u);
            System.out.printf("  %sLeave: %s%n", "  ".repeat(depth), g.name(u));
        }

        void printResults() {
            System.out.print("  Visit order  : ");
            visitOrder.forEach(v -> System.out.print(g.name(v) + " → "));
            System.out.println("END");
            System.out.print("  Finish order : ");
            finishOrder.forEach(v -> System.out.print(g.name(v) + " → "));
            System.out.println("END");
            System.out.print("  All reachable: ");
            visitOrder.forEach(v -> System.out.print(g.name(v) + " "));
            System.out.println();
        }
    }

    // ─── B: BFS – Shortest Hop Count ─────────────────────────────────────────
    static class BFS {
        static int[] shortestHops(Graph g, int source) {
            int[] dist = new int[g.V];
            Arrays.fill(dist, -1);
            Queue<Integer> queue = new LinkedList<>();
            dist[source] = 0;
            queue.offer(source);

            System.out.printf("%n  BFS from: %s%n", g.name(source));
            int level = 0;
            while (!queue.isEmpty()) {
                int size = queue.size();
                System.out.printf("  Level %d: ", level);
                for (int i = 0; i < size; i++) {
                    int u = queue.poll();
                    System.out.print(g.name(u) + " ");
                    for (int v : g.adj.get(u)) {
                        if (dist[v] == -1) {
                            dist[v] = dist[u] + 1;
                            queue.offer(v);
                        }
                    }
                }
                System.out.println();
                level++;
            }
            return dist;
        }
    }

    // ─── C: Tarjan's SCC ─────────────────────────────────────────────────────
    static class TarjanSCC {
        private final Graph g;
        private final int[] disc, low;
        private final boolean[] onStack;
        private final Deque<Integer> stack = new ArrayDeque<>();
        private int timer = 0;
        private final List<List<Integer>> sccs = new ArrayList<>();

        TarjanSCC(Graph g) {
            this.g       = g;
            this.disc    = new int[g.V];
            this.low     = new int[g.V];
            this.onStack = new boolean[g.V];
            Arrays.fill(disc, -1);
        }

        void run() {
            for (int i = 0; i < g.V; i++)
                if (disc[i] == -1) dfs(i);
        }

        private void dfs(int u) {
            disc[u] = low[u] = timer++;
            stack.push(u);
            onStack[u] = true;

            System.out.printf("  Visit %s  disc=%d  low=%d%n", g.name(u), disc[u], low[u]);

            List<Integer> nbrs = new ArrayList<>(g.adj.get(u));
            Collections.sort(nbrs);
            for (int v : nbrs) {
                if (disc[v] == -1) {
                    dfs(v);
                    low[u] = Math.min(low[u], low[v]);
                } else if (onStack[v]) {
                    low[u] = Math.min(low[u], disc[v]);
                }
            }

            System.out.printf("  Back %s   disc=%d  low=%d%n", g.name(u), disc[u], low[u]);

            // u is root of an SCC
            if (low[u] == disc[u]) {
                List<Integer> scc = new ArrayList<>();
                while (true) {
                    int w = stack.pop();
                    onStack[w] = false;
                    scc.add(w);
                    if (w == u) break;
                }
                sccs.add(scc);
            }
        }

        void printSCCs() {
            System.out.printf("%n  Found %d SCCs:%n", sccs.size());
            for (int i = 0; i < sccs.size(); i++) {
                List<Integer> scc = sccs.get(i);
                System.out.printf("  SCC %d (size %d): { ", i + 1, scc.size());
                scc.forEach(v -> System.out.print(g.name(v) + " "));
                System.out.println("}");
            }
        }
    }

    // ─── Main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║  CO3: Graph Traversal – DFS / BFS / Tarjan SCC      ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");

        // ── A: Microservice DFS ───────────────────────────────────────────────
        System.out.println("\n═══ A: Microservice Call-Graph DFS ═══");
        // 0=api,1=auth,2=catalog,3=cart,4=payment,5=inventory,6=ship,7=notif,8=analytics
        Graph micro = new Graph(9);
        String[] svcNames = {"api","auth","catalog","cart","payment","inventory","ship","notif","analytics"};
        for (int i = 0; i < svcNames.length; i++) micro.label(i, svcNames[i]);
        micro.addEdge(0,1); micro.addEdge(0,2); micro.addEdge(0,3);
        micro.addEdge(3,5); micro.addEdge(3,4); micro.addEdge(4,7);
        micro.addEdge(4,8); micro.addEdge(6,5); micro.addEdge(6,7);
        micro.addEdge(2,5); micro.addEdge(1,8); micro.addEdge(4,6);

        DFS dfs = new DFS(micro);
        dfs.run(0); // from 'api'
        dfs.printResults();

        // ── B: IRCTC BFS Minimum Hops ────────────────────────────────────────
        System.out.println("\n═══ B: IRCTC Railway BFS – Minimum Train Changes ═══");
        // 0=SBC,1=MAS,2=HWH,3=PNBE,4=NDLS,5=CSTM,6=HYD,7=BPL
        Graph rail = new Graph(8);
        String[] stations = {"SBC","MAS","HWH","PNBE","NDLS","CSTM","HYD","BPL"};
        for (int i = 0; i < stations.length; i++) rail.label(i, stations[i]);
        int[][] edges = {{0,1},{0,6},{1,2},{1,5},{5,4},{5,6},{4,2},{4,7},{2,3},{7,3},{6,4}};
        for (int[] e : edges) { rail.addEdge(e[0],e[1]); rail.addEdge(e[1],e[0]); }

        int[] dist = BFS.shortestHops(rail, 0); // from SBC
        System.out.println("  Hop count from SBC to each station:");
        for (int i = 0; i < stations.length; i++)
            System.out.printf("    SBC → %-5s : %d hops%n", stations[i], dist[i]);

        // Reconstruct path SBC → PNBE (index 3)
        System.out.println("  Minimum hops SBC → PNBE = " + dist[3]);

        // ── C: MS Teams Tarjan SCC ────────────────────────────────────────────
        System.out.println("\n═══ C: MS Teams Meeting Graph – Tarjan's SCC ═══");
        // 0=m1..7=m8
        Graph teams = new Graph(8);
        for (int i = 0; i < 8; i++) teams.label(i, "m" + (i+1));
        teams.addEdge(0,1); teams.addEdge(1,2); teams.addEdge(2,0); // m1-m2-m3 cycle
        teams.addEdge(2,3); teams.addEdge(3,4); teams.addEdge(4,5); // m3→m4→m5→m6
        teams.addEdge(5,3);                                          // m6→m4 (cycle)
        teams.addEdge(5,6); teams.addEdge(6,7); teams.addEdge(7,6); // m7-m8 cycle

        TarjanSCC tarjan = new TarjanSCC(teams);
        System.out.println("  Running Tarjan's DFS:");
        tarjan.run();
        tarjan.printSCCs();

        // ── Complexity Summary ────────────────────────────────────────────────
        System.out.println("\n═══ Time Complexity Summary ═══");
        System.out.println("  DFS (V=9, E=12)       : O(V+E) = O(21)");
        System.out.println("  BFS (V=8, E=11)       : O(V+E) = O(19)");
        System.out.println("  Tarjan's SCC (V=8,E=10): O(V+E) = O(18)");
        System.out.println("  All algorithms are linear in graph size.");
    }
}
