import java.util.function.Function;

public class PathFinder {
    private final Graph<String> graph;

    public PathFinder(Graph<String> graph) {
        this.graph = graph;
    }

    public Graph.Path<String> findScenicRoute(String start, int maxStops, double maxDistance) {
        Function<Graph.Path<String>, Double> scenicScore = path -> {
            long scenicCount = path.nodes().stream()
                    .filter(node -> node.startsWith("Scenic"))
                    .count();
            return scenicCount * 10 - path.totalWeight();
        };

        return graph.findBestRoutes(start, maxStops, maxDistance, scenicScore).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No scenic route found within constraints"));
    }

    public Graph.Path<String> findShortestRoute(String start, String destination) {
        return graph.shortestPath(start, destination)
                .orElseThrow(() -> new IllegalArgumentException("No route exists between " + start + " and " + destination));
    }
}
