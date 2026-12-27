import java.awt.Color;
import java.io.Serializable;
import java.time.LocalDate;

public class Room implements Serializable {
    private String type;
    private double price;
    private Color color;
    private boolean occupied;
    private String guestName;
    private String contact;
    private int floor;   // ชั้น
    private int number;  // เลขห้อง

    public Room(String type, double price, int floor, int number) {
        this.type = type;
        this.price = price;
        this.color = Color.GREEN; // ห้องว่าง
        this.occupied = false;
        this.floor = floor;
        this.number = number;
    }

    public String getType() { return type; }
    public double getPrice() { return price; }
    public Color getColor() { return color; }
    public boolean isOccupied() { return occupied; }
    public String getGuestName() { return guestName; }
    public String getContact() { return contact; }
    public int getFloor() { return floor; }
    public int getNumber() { return number; }

    public void checkIn(String guestName, String contact) {
        this.guestName = guestName;
        this.contact = contact;
        this.occupied = true;
        this.color = Color.RED;
    }

    public void checkOut() {
        this.guestName = null;
        this.contact = null;
        this.occupied = false;
        this.color = Color.GREEN;
    }

    public void setType(String type) { this.type = type; }
    public void setPrice(double price) { this.price = price; }
    public void setColor(Color color) { this.color = color; }
}
