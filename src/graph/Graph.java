package graph;

import models.Person;

public class Graph {

    private int[][] adjacencyMatrix;
    private Person[] vertices;

    /*
     * Constructeur de la classe Graph.
     *
     * @param vertices Le tableau des sommets (personnes) du graphe.
     */
    public Graph(Person[] vertices) {
        this.vertices = vertices;
        adjacencyMatrix = new int[vertices.length][vertices.length];
    }

    /*
     * Trouve l'indice d'un sommet dans le tableau des sommets.
     *
     * @param name Le nom du sommet.
     * 
     * @return L'indice du sommet, ou -1 s'il n'existe pas.
     */
    private int findVertexIndex(String name) {
        for (int i = 0; i < vertices.length; i++) {
            if (vertices[i].getName().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    /*
     * Ajoute une arête au graphe.
     *
     * @param source Le nom de la personne source.
     * 
     * @param destination Le nom de la personne destination.
     */
    public void addEdge(String source, String destination) {
        int sourceIndex = findVertexIndex(source);
        int destinationIndex = findVertexIndex(destination);

        if (sourceIndex == -1 || destinationIndex == -1) {
            throw new IllegalArgumentException("Personne inconnue");
        }

        adjacencyMatrix[sourceIndex][destinationIndex] = 1;
        adjacencyMatrix[destinationIndex][sourceIndex] = 1;
    }

    /*
     * Vérifie si une arête existe entre deux personnes.
     *
     * @param source La personne source.
     * 
     * @param destination La personne destination.
     * 
     * @return true si l'arête existe, false sinon.
     */
    public boolean hasEdge(Person source, Person destination) {
        int sourceIndex = findVertexIndex(source.getName());
        int destinationIndex = findVertexIndex(destination.getName());

        if (sourceIndex == -1 || destinationIndex == -1) {
            throw new IllegalArgumentException("Personne inconnue");
        }

        return adjacencyMatrix[sourceIndex][destinationIndex] == 1;
    }

    /*
     * Affiche le graphe.
     */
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
