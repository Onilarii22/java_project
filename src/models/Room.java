package models;

public class Room {

    private String name;
    private boolean occupied;

    /*
     * Constructeur de la classe Room.
     * 
     * @param name Le nom de la chambre.
     */
    public Room(String name) {
        this.name = name;
        this.occupied = false;
    }

    /* Renvoie le nom de la chambre. */
    public String getName() {
        return name;
    }

    /* Renvoie true si la chambre est occupée, false sinon. */
    public boolean isOccupied() {
        return occupied;
    }

    /**
     * Mets à jour l'occupation des chambres en fonction des personnes déjà
     * affectées.
     * 
     * @param occupied true si la chambre est occupée, false sinon
     *
     * @return void
     */
    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

}
