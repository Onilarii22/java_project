package models;

public class Person {

    private String name;
    private Room[] preferences;
    private Room assignedRoom;

    /*
     * Constructeur de la classe Person.
     * 
     * @param name Le nom de la personne.
     */
    public Person(String name) {
        this.name = name;
        this.preferences = new Room[0]; // initialiser le tableau des préférences à une taille de 0
    }

    /*
     * Renvoie le nom de la personne.
     * 
     * @return Le nom de la personne.
     */
    public String getName() {
        return name;
    }

    /*
     * Renvoie les préférences de la personne.
     * 
     * @return Le tableau des préférences de la personne.
     */
    public Room[] getPreferences() {
        return preferences;
    }

    /*
     * Renvoie la chambre attribuée à la personne.
     * 
     * @return La chambre attribuée à la personne.
     */
    public Room getAssignedRoom() {
        return assignedRoom;
    }

    /*
     * Définit la chambre attribuée à la personne.
     * 
     * @param room La chambre à attribuer.
     */
    public void setAssignedRoom(Room room) {
        this.assignedRoom = room;
    }

    /*
     * Définit les préférences de la personne.
     * 
     * @param preferences Le tableau des préférences à définir.
     */
    public void setPreferences(Room[] preferences) {
        this.preferences = preferences;
    }
}
