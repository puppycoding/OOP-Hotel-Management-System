import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class StatisticsManager {

    private final List<BookingFileManager.BookingInfo> allBookings;
    private final List<Hotel> allHotels;
    private final HotelManager hotelManager;

    public StatisticsManager() {
        this.hotelManager = new HotelManager();
        this.allBookings = BookingFileManager.loadAllBookings();
        this.allHotels = hotelManager.getHotels();
    }

    // --- เมธอดคำนวณภาพรวม (เหมือนเดิม) ---
    public int getTotalHotels() { return allHotels.size(); }
    public int getTotalRooms() { return allHotels.stream().mapToInt(h -> h.getFloors() * h.getRoomsPerFloor()).sum(); }
    public int getTotalBookings() { return allBookings.size(); }
    public double getTotalRevenue() { return allBookings.stream().mapToDouble(BookingFileManager.BookingInfo::getPrice).sum(); }
    public double getAverageRevenuePerBooking() {
        if (allBookings.isEmpty()) return 0.0;
        return getTotalRevenue() / getTotalBookings();
    }

    // --- (ใหม่) เมธอดคำนวณสถิติยอดนิยม ---
    public String getMostPopularRoom() {
        if (allBookings.isEmpty()) return "N/A";

        // สร้าง Key ที่ไม่ซ้ำกันสำหรับแต่ละห้อง เช่น "GGHotel-F5-R2"
        Function<BookingFileManager.BookingInfo, String> roomIdentifier = b ->
                String.format("%s-F%d-R%d", b.getHotelName(), b.getFloor() + 1, b.getRoom());

        return allBookings.stream()
                .collect(Collectors.groupingBy(roomIdentifier, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    public String getMostPopularRoomType() {
        if (allBookings.isEmpty()) return "N/A";

        // นับจำนวนการจองของแต่ละประเภทห้อง
        return allBookings.stream()
                // แปลง BookingInfo ไปเป็น Room Type String (จัดการกรณีหาห้องไม่เจอ)
                .map(booking -> {
                    Hotel hotel = hotelManager.findHotelByName(booking.getHotelName());
                    if (hotel != null) {
                        // Room number ใน BookingInfo เริ่มจาก 1, แต่ array index เริ่มจาก 0
                        Room room = hotel.getRoom(booking.getFloor(), booking.getRoom() - 1);
                        if (room != null) {
                            return room.getType();
                        }
                    }
                    return "Unknown"; // กรณีหาโรงแรมหรือห้องไม่เจอ
                })
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    // --- เมธอดคำนวณแบบจำแนก (เหมือนเดิม) ---
    public Map<String, Long> getBookingsPerHotel() { /* ... เหมือนเดิม ... */ return null; }
    public Map<String, Double> getRevenuePerHotel() { /* ... เหมือนเดิม ... */ return null; }
    public Map<String, Long> getBookingsByMonth() { /* ... เหมือนเดิม ... */ return null; }
    public Map<String, Double> getRevenueByMonth() { /* ... เหมือนเดิม ... */ return null; }


    // --- DTO ที่อัปเกรดแล้ว ---
    public static class StatisticsDTO {
        // ภาพรวม
        int totalHotels, totalRooms, totalBookings;
        double totalRevenue, averageRevenuePerBooking;
        String mostPopularRoom, mostPopularRoomType; // เพิ่ม 2 field ใหม่

        // สถิติแบบจำแนก
        Map<String, Long> bookingsPerHotel;
        Map<String, Double> revenuePerHotel;
        Map<String, Long> bookingsByMonth;
        Map<String, Double> revenueByMonth;

        public StatisticsDTO(StatisticsManager manager) {
            this.totalHotels = manager.getTotalHotels();
            this.totalRooms = manager.getTotalRooms();
            this.totalBookings = manager.getTotalBookings();
            this.totalRevenue = manager.getTotalRevenue();
            this.averageRevenuePerBooking = manager.getAverageRevenuePerBooking();
            this.mostPopularRoom = manager.getMostPopularRoom(); // เพิ่มข้อมูลใหม่
            this.mostPopularRoomType = manager.getMostPopularRoomType(); // เพิ่มข้อมูลใหม่

            // โค้ดส่วนนี้ควรจะเรียกเมธอดจริงๆ ไม่ใช่ return null
            this.bookingsPerHotel = manager.allBookings.stream().collect(Collectors.groupingBy(BookingFileManager.BookingInfo::getHotelName, Collectors.counting()));
            this.revenuePerHotel = manager.allBookings.stream().collect(Collectors.groupingBy(BookingFileManager.BookingInfo::getHotelName, Collectors.summingDouble(BookingFileManager.BookingInfo::getPrice)));
            this.bookingsByMonth = manager.allBookings.stream().collect(Collectors.groupingBy(b -> b.getDate().getMonth().toString(), Collectors.counting()));
            this.revenueByMonth = manager.allBookings.stream().collect(Collectors.groupingBy(b -> b.getDate().getMonth().toString(), Collectors.summingDouble(BookingFileManager.BookingInfo::getPrice)));
        }
    }
}