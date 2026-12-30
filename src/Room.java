public class Room {

    private String name;
    private boolean occupied;

    public Room(String name) {
        this.name = name;
        this.occupied = false;
    }

    public String getName() {
        return name;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

}
