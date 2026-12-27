import java.time.LocalDate;

public class BookingInfo {
    private String hotelName;
    private int floor;
    private int room;
    private LocalDate date;
    private String guestName;
    private String phone;
    private double price;

    public BookingInfo(String hotelName, int floor, int room, LocalDate date,
                       String guestName, String phone, double price) {
        this.hotelName = hotelName;
        this.floor = floor;
        this.room = room;
        this.date = date;
        this.guestName = guestName;
        this.phone = phone;
        this.price = price;
    }

    public String getHotelName() { return hotelName; }
    public int getFloor() { return floor; }
    public int getRoom() { return room; }
    public LocalDate getDate() { return date; }
    public String getGuestName() { return guestName; }
    public String getPhone() { return phone; }
    public double getPrice() { return price; }
}
