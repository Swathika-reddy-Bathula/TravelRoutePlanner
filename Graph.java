import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Graph<T> {
    private final Map<T, List<Edge<T>>> adjacency = new LinkedHashMap<>();

    public static final class Edge<T> {
        private final T target;
        private final double weight;
        private final String label;

        public Edge(T target, double weight, String label) {
            this.target = target;
            this.weight = weight;
            this.label = label;
        }

        public T target() {
            return target;
        }

        public double weight() {
            return weight;
        }

        public String label() {
            return label;
        }
    }

    public static final class Path<T> {
        private final List<T> nodes;
        private final double totalWeight;

        public Path(List<T> nodes, double totalWeight) {
            if (nodes == null || nodes.isEmpty()) {
                throw new IllegalArgumentException("Path must contain at least one node");
            }
            this.nodes = nodes;
            this.totalWeight = totalWeight;
        }

        public List<T> nodes() {
            return nodes;
        }

        public double totalWeight() {
            return totalWeight;
        }

        public T start() {
            return nodes.get(0);
        }

        public T end() {
            return nodes.get(nodes.size() - 1);
        }

        public boolean contains(T node) {
            return nodes.contains(node);
        }
    }

    public Graph<T> addNode(T node) {
        adjacency.computeIfAbsent(node, ignored -> new ArrayList<>());
        return this;
    }

    public Graph<T> addEdge(T source, T target, double weight, String label) {
        addNode(source);
        addNode(target);
        adjacency.get(source).add(new Edge<>(target, weight, label));
        return this;
    }

    public Graph<T> addUndirectedEdge(T nodeA, T nodeB, double weight, String label) {
        addEdge(nodeA, nodeB, weight, label);
        addEdge(nodeB, nodeA, weight, label);
        return this;
    }

    public Collection<T> nodes() {
        return Collections.unmodifiableSet(adjacency.keySet());
    }

    public List<Edge<T>> neighbors(T node) {
        return adjacency.getOrDefault(node, Collections.emptyList());
    }

    public Optional<Path<T>> shortestPath(T source, T target) {
        if (!adjacency.containsKey(source) || !adjacency.containsKey(target)) {
            return Optional.empty();
        }

        Map<T, Double> distance = new HashMap<>();
        Map<T, T> predecessor = new HashMap<>();
        PriorityQueue<Map.Entry<T, Double>> queue = new PriorityQueue<Map.Entry<T, Double>>(new Comparator<Map.Entry<T, Double>>() {
            @Override
            public int compare(Map.Entry<T, Double> a, Map.Entry<T, Double> b) {
                return Double.compare(a.getValue(), b.getValue());
            }
        });

        for (T node : adjacency.keySet()) {
            distance.put(node, Double.POSITIVE_INFINITY);
        }
        distance.put(source, 0.0);
        queue.offer(new java.util.AbstractMap.SimpleEntry<T, Double>(source, 0.0));

        while (!queue.isEmpty()) {
            Map.Entry<T, Double> current = queue.poll();
            T node = current.getKey();
            double currentDistance = current.getValue();
            if (currentDistance > distance.get(node)) {
                continue;
            }
            if (node.equals(target)) {
                break;
            }
            for (Edge<T> edge : neighbors(node)) {
                double candidate = currentDistance + edge.weight();
                if (candidate < distance.get(edge.target())) {
                    distance.put(edge.target(), candidate);
                    predecessor.put(edge.target(), node);
                    queue.offer(new java.util.AbstractMap.SimpleEntry<>(edge.target(), candidate));
                }
            }
        }

        if (distance.get(target).isInfinite()) {
            return Optional.empty();
        }

        List<T> path = new ArrayList<>();
        for (T step = target; step != null; step = predecessor.get(step)) {
            path.add(step);
        }
        Collections.reverse(path);
        return Optional.of(new Path<>(path, distance.get(target)));
    }

    public List<Path<T>> topologicalOrder() {
        Map<T, Integer> inDegree = new HashMap<T, Integer>();
        for (T node : adjacency.keySet()) {
            inDegree.put(node, 0);
        }
        for (List<Edge<T>> edges : adjacency.values()) {
            for (Edge<T> edge : edges) {
                inDegree.put(edge.target(), inDegree.get(edge.target()) + 1);
            }
        }

        Deque<T> queue = new ArrayDeque<>();
        inDegree.forEach((node, degree) -> {
            if (degree == 0) queue.add(node);
        });

        List<T> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            T node = queue.remove();
            order.add(node);
            for (Edge<T> edge : neighbors(node)) {
                inDegree.put(edge.target(), inDegree.get(edge.target()) - 1);
                if (inDegree.get(edge.target()) == 0) {
                    queue.add(edge.target());
                }
            }
        }

        if (order.size() != adjacency.size()) {
            throw new IllegalStateException("Graph contains a cycle and cannot be topologically sorted");
        }

        return java.util.Arrays.asList(new Path<>(order, 0));
    }

    public List<Path<T>> findBestRoutes(T start,
                                        int maxStops,
                                        double maxDistance,
                                        Function<Path<T>, Double> scoreFunction) {
        List<Path<T>> bestRoutes = new ArrayList<Path<T>>();
        PriorityQueue<ExplorationState<T>> stateQueue = new PriorityQueue<ExplorationState<T>>();
        Path<T> initialPath = new Path<T>(java.util.Collections.singletonList(start), 0);
        stateQueue.offer(new ExplorationState<T>(initialPath, scoreFunction.apply(initialPath)));

        while (!stateQueue.isEmpty()) {
            ExplorationState<T> state = stateQueue.poll();
            Path<T> path = state.path();
            if (path.nodes().size() - 1 > maxStops || path.totalWeight() > maxDistance) {
                continue;
            }
            bestRoutes.add(path);
            if (path.nodes().size() - 1 == maxStops) {
                continue;
            }
            for (Edge<T> edge : neighbors(path.end())) {
                if (path.contains(edge.target())) {
                    continue;
                }
                List<T> nextNodes = new ArrayList<T>(path.nodes());
                nextNodes.add(edge.target());
                Path<T> nextPath = new Path<T>(nextNodes, path.totalWeight() + edge.weight());
                if (nextPath.totalWeight() <= maxDistance) {
                    stateQueue.offer(new ExplorationState<T>(nextPath, scoreFunction.apply(nextPath)));
                }
            }
        }

        java.util.Collections.sort(bestRoutes, new java.util.Comparator<Path<T>>() {
            @Override
            public int compare(Path<T> a, Path<T> b) {
                int scoreCompare = Double.compare(scoreFunction.apply(b), scoreFunction.apply(a));
                if (scoreCompare != 0) {
                    return scoreCompare;
                }
                return Double.compare(a.totalWeight(), b.totalWeight());
            }
        });
        if (bestRoutes.size() > 5) {
            return bestRoutes.subList(0, 5);
        }
        return bestRoutes;
    }

    private static final class ExplorationState<T> implements Comparable<ExplorationState<T>> {
        private final Path<T> path;
        private final double score;

        private ExplorationState(Path<T> path, double score) {
            this.path = path;
            this.score = score;
        }

        public Path<T> path() {
            return path;
        }

        @Override
        public int compareTo(ExplorationState<T> other) {
            return Double.compare(other.score, score);
        }
    }
}
