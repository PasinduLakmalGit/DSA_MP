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
    public void addEdge(int soures, int destination){
        adjacencyList.get(soures).add(destination);
        adjacencyList.get(destination).add(soures);
    }

    

}
