import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        Graph<String> network = new Graph<>();

        network.addUndirectedEdge("Airport", "Downtown", 15.0, "Express")
                .addUndirectedEdge("Airport", "ScenicLake", 18.5, "LakeView")
                .addUndirectedEdge("Downtown", "Museum", 4.0, "Metro")
                .addUndirectedEdge("Museum", "ScenicLake", 6.0, "Walkway")
                .addUndirectedEdge("ScenicLake", "ObservationDeck", 3.2, "Trail")
                .addUndirectedEdge("Downtown", "ObservationDeck", 8.5, "Bus")
                .addUndirectedEdge("ObservationDeck", "Harbor", 5.0, "Shuttle")
                .addUndirectedEdge("Museum", "Harbor", 12.0, "Taxi");

        PathFinder pathFinder = new PathFinder(network);

        System.out.println("--- Complex Java travel planning demo ---");
        System.out.println("The network is bidirectional, so you can travel in either direction.");

        String[] nodes = {"Airport", "Downtown", "Museum", "ScenicLake", "ObservationDeck", "Harbor"};
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.println("Select source node:");
        for (int i = 0; i < nodes.length; i++) {
            System.out.println((i + 1) + ". " + nodes[i]);
        }
        int sourceChoice = readChoice(scanner, nodes.length);
        String source = nodes[sourceChoice - 1];

        System.out.println("\nSelect destination node:");
        for (int i = 0; i < nodes.length; i++) {
            System.out.println((i + 1) + ". " + nodes[i]);
        }
        int destinationChoice = readChoice(scanner, nodes.length);
        String destination = nodes[destinationChoice - 1];

        try {
            Graph.Path<String> shortest = pathFinder.findShortestRoute(source, destination);
            System.out.println("\nShortest route from " + source + " to " + destination + ":");
            printPath(shortest);
        } catch (IllegalArgumentException ex) {
            System.out.println("\nError: " + ex.getMessage());
        }

        try {
            Optional<Graph.Path<String>> sortedOrder = Optional.of(network.topologicalOrder().get(0));
            sortedOrder.ifPresent(path -> {
                System.out.println("\nTopological ordering of network nodes (if acyclic):");
                System.out.println(String.join(" -> ", path.nodes()));
            });
        } catch (IllegalStateException ex) {
            System.out.println("\nTopological ordering unavailable: graph is cyclic due to bidirectional routes.");
        }
    }

    private static void printPath(Graph.Path<String> path) {
        System.out.println("Nodes: " + String.join(" -> ", path.nodes()));
        System.out.printf("Total distance: %.1f\n", path.totalWeight());
    }

    private static int readChoice(java.util.Scanner scanner, int maxChoice) {
        while (true) {
            System.out.print("Enter number (1-" + maxChoice + "): ");
            String line = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(line);
                if (choice >= 1 && choice <= maxChoice) {
                    return choice;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Invalid selection. Please enter a valid number between 1 and " + maxChoice + ".");
        }
    }
}
