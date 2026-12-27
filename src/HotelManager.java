import java.util.ArrayList;

public class HotelManager {
    private ArrayList<Hotel> hotels;

    // Constructor โหลดข้อมูลจากไฟล์
    public HotelManager() {
        hotels = HotelData.loadHotels();
    }

    // คืนค่า List โรงแรม
    public ArrayList<Hotel> getHotels() {
        return hotels;
    }

    // เพิ่มโรงแรมใหม่
    public void addHotel(Hotel hotel) {
        if (hotel != null) {
            hotels.add(hotel);
            saveHotels(); // บันทึกทันที
        }
    }

    // ลบโรงแรม
    public void removeHotel(Hotel hotel) {
        if (hotel != null) {
            hotels.remove(hotel);
            saveHotels(); // บันทึกทันที
        }
    }

    public void deleteHotel(Hotel hotel) {
        if (hotel != null) {
            hotels.remove(hotel);
            saveHotels(); // บันทึกไฟล์ทันที
        }
    }

    // บันทึกข้อมูลโรงแรมลงไฟล์
    public void saveHotels() {
        HotelData.saveHotels(hotels);
    }

    // หาโรงแรมตามชื่อ
    public Hotel findHotelByName(String name) {
        for (Hotel hotel : hotels) {
            if (hotel.getName().equalsIgnoreCase(name)) {
                return hotel;
            }
        }
        return null;
    }
}
