import java.io.Serializable;

public class Hotel implements Serializable {
    private String name;
    private int floors;
    private int roomsPerFloor;
    private Room[][] rooms;

    // Constructor
    public Hotel(String name, int floors, int roomsPerFloor) {
        this.name = name;
        this.floors = floors;
        this.roomsPerFloor = roomsPerFloor;
        rooms = new Room[floors][roomsPerFloor];
        for (int f = 0; f < floors; f++) {
            for (int r = 0; r < roomsPerFloor; r++) {
                rooms[f][r] = new Room("Standard", 1000, f, r + 1);
            }
        }
    }


    // Getter
    public String getName() {
        return name;
    }

    public int getFloors() {
        return floors;
    }

    public int getRoomsPerFloor() {
        return roomsPerFloor;
    }

    public Room getRoom(int floor, int roomIndex) {
        if(floor < 0 || floor >= floors || roomIndex < 0 || roomIndex >= roomsPerFloor){
            return null;
        }
        return rooms[floor][roomIndex];
    }

    public Room[][] getAllRooms() {
        return rooms;
    }

    @Override
    public String toString() {
        return name; // ใช้แสดงชื่อโรงแรมใน JList หรือ ComboBox
    }
}
