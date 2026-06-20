import java.util.*;

public class TwitterReachBFS {

    static class Node {
        String user;
        int depth;

        Node(String user, int depth) {
            this.user = user;
            this.depth = depth;
        }
    }

    public static void main(String[] args) {

        Map<String, List<String>> graph = new HashMap<>();

        graph.put("A", Arrays.asList("B", "C"));
        graph.put("B", Arrays.asList("D", "E"));
        graph.put("C", Arrays.asList("E", "F"));
        graph.put("D", Arrays.asList("G"));
        graph.put("E", Arrays.asList("G", "H"));
        graph.put("F", Arrays.asList("H", "I"));
        graph.put("G", new ArrayList<>());
        graph.put("H", new ArrayList<>());
        graph.put("I", new ArrayList<>());

        String source = "A";
        int maxDepth = 3;

        Queue<Node> queue = new LinkedList<>();
        Set<String> visited = new LinkedHashSet<>();

        queue.add(new Node(source, 0));
        visited.add(source);

        System.out.println("BFS Traversal:");

        while (!queue.isEmpty()) {

            Node current = queue.poll();

            System.out.println(current.user + " (Depth " + current.depth + ")");

            if (current.depth == maxDepth)
                continue;

            for (String neighbour : graph.get(current.user)) {

                if (!visited.contains(neighbour)) {
                    visited.add(neighbour);
                    queue.add(new Node(neighbour, current.depth + 1));
                }
            }
        }

        visited.remove(source);

        System.out.println("\nReachable Users:");
        System.out.println(visited);

        System.out.println("\nTotal Reach = " + visited.size() + " users");
    }
}