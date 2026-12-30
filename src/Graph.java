public class Graph {

    private int[][] adjacencyMatrix;
    private Person[] vertices;

    public Graph(Person[] vertices) {
        this.vertices = vertices;
        adjacencyMatrix = new int[vertices.length][vertices.length];
    }

    private int findVertexIndex(String name) {
        for (int i = 0; i < vertices.length; i++) {
            if (vertices[i].getName().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    public void addEdge(String source, String destination) {
        int sourceIndex = findVertexIndex(source);
        int destinationIndex = findVertexIndex(destination);

        if (sourceIndex == -1 || destinationIndex == -1) {
            throw new IllegalArgumentException("Personne inconnue");
        }

        adjacencyMatrix[sourceIndex][destinationIndex] = 1;
        adjacencyMatrix[destinationIndex][sourceIndex] = 1;
    }

    public boolean hasEdge(Person source, Person destination) {
        int sourceIndex = findVertexIndex(source.getName());
        int destinationIndex = findVertexIndex(destination.getName());

        if (sourceIndex == -1 || destinationIndex == -1) {
            throw new IllegalArgumentException("Personne inconnue");
        }

        return adjacencyMatrix[sourceIndex][destinationIndex] == 1;
    }

    public void printGraph() {
        for (int i = 0; i < vertices.length; i++) {
            System.out.print(vertices[i].getName() + ": ");
            for (int j = 0; j < vertices.length; j++) {
                if (adjacencyMatrix[i][j] == 1) {
                    System.out.print(vertices[j].getName() + " ");
                }
            }
            System.out.println();
        }
    }

}
