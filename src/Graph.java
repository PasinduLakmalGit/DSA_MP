import java.util.*;
public class Graph {
            // nodes       // edges (linked list)   
    private Map<Integer, List<Integer>> adjacencyList;

    // Constructor
    public Graph(){
        this.adjacencyList = new HashMap<>(); // Initialize the adjacency list as a HashMap // HashMap Holds the egers
    }

    // Add a vertex to the graph
    public void addVertex(int vertex){
        adjacencyList.put(vertex, new LinkedList<>());
    }

    // add an edge between two vertices
    public void addEdge(int source, int destination){
        adjacencyList.get(source).add(destination);
        adjacencyList.get(destination).add(source);
    }

    // remove an edge between two vertices
    public void removeEdge(int source, int destination){
        adjacencyList.get(source).remove((Integer)destination);
        adjacencyList.get(source).remove((Integer) destination);
    }

    // remove a vertex from the graph
    public void removeVertex(int vertex){
        adjacencyList.remove(vertex); // the completely remove that particular vertex

        //Remove an edge between two vertices
        for (List<Integer> neighbors : adjacencyList.values()){
            neighbors.remove((Integer) vertex);
        }
    }

    // Print the graph as an adjacency list
    public void printGraph(){
        for (Integer vertex : new TreeSet<>(adjacencyList.keySet())){
            System.out.print(vertex + " -> ");

            List<Integer> neighbors = adjacencyList.get(vertex);
            for (int i = 0; i < neighbors.size(); i++){
                System.out.print(neighbors.get(i));
                if (i < neighbors.size() - 1){
                    System.out.print(", ");
                }
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        Graph graph = new Graph();

        graph.addVertex(1);
        graph.addVertex(2);
        graph.addVertex(3);
        graph.addVertex(4);

        graph.addEdge(1, 2);
        graph.addEdge(1, 3);
        graph.addEdge(2, 4);
        graph.addEdge(3, 4);
        graph.addEdge(1, 4);

        graph.printGraph();
    }
}
