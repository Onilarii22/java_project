public class Room {

    private String roomName;
    private boolean state;

    public Room(String roomName) {
        this.roomName = roomName;
        this.state = false;
    }

    public String getName() {
        return roomName;
    }

    public boolean isOccupied() {
        return state;
    }

    public void setOccupied(boolean state) {
        this.state = state;
    }

}
