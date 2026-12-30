public class Person {

    private String name;
    private Room[] preferences;
    private Room assignedRoom;

    public Person(String name) {
        this.name = name;
        this.preferences = new Room[0]; // initialiser le tableau des préférences à une taille de 0
    }

    public String getName() {
        return name;
    }

    public Room[] getPreferences() {
        return preferences;
    }

    public Room getAssignedRoom() {
        return assignedRoom;
    }

    public void setAssignedRoom(Room room) {
        this.assignedRoom = room;
    }

    public void setPreferences(Room[] preferences) {
        this.preferences = preferences;
    }
}
