import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingFileManager {
    private static final String FILE_NAME = "BookingRecords.txt";

    public static class BookingInfo {
        // ... (โค้ดใน Inner Class นี้เหมือนเดิมทุกประการ) ...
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
        public String toCSV() {
            return String.join(",", hotelName, String.valueOf(floor), String.valueOf(room),
                    date.toString(), guestName, phone, String.valueOf(price));
        }
        public static BookingInfo fromCSV(String line) {
            try {
                String[] parts = line.split(",");
                if (parts.length < 7) {
                    System.err.println("[Warning] Skipping invalid line (not enough data): " + line);
                    return null;
                }
                return new BookingInfo(
                        parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                        LocalDate.parse(parts[3]), parts[4], parts[5], Double.parseDouble(parts[6])
                );
            } catch (NumberFormatException | DateTimeParseException e) {
                System.err.println("[Error] Skipping invalid line due to format error: " + line + " -> " + e.getMessage());
                return null;
            }
        }
    }

    public static List<BookingInfo> loadAllBookings() {
        List<BookingInfo> bookings = new ArrayList<>();
        File file = new File(FILE_NAME);

        // (ปรับปรุง) เพิ่มการตรวจสอบที่ชัดเจน
        if (!file.exists() || !file.canRead()) {
            System.err.println("[Error] Cannot find or read " + FILE_NAME + ". Statistics will be empty.");
            System.err.println("Current working directory is: " + Paths.get("").toAbsolutePath());
            return bookings; // คืนค่า List ว่างถ้าไม่มีไฟล์
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            System.out.println("Reading from " + FILE_NAME + "...");
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue; // ข้ามบรรทัดว่าง
                BookingInfo info = BookingInfo.fromCSV(line);
                if (info != null) {
                    bookings.add(info);
                }
            }
            System.out.println("Finished reading. Found " + bookings.size() + " booking records.");
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    // ... (เมธอดที่เหลือทั้งหมดเหมือนเดิม) ...
    public static void saveAllBookings(List<BookingInfo> bookings) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, false))) {
            for (BookingInfo info : bookings) {
                writer.write(info.toCSV());
                writer.newLine();
            }
        } catch (IOException e) { e.printStackTrace(); }
    }
    public static void addBooking(BookingInfo newBooking) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            writer.write(newBooking.toCSV());
            writer.newLine();
        } catch (IOException e) { e.printStackTrace(); }
    }
    public static void cancelBooking(String hotelName, int floor, int room, LocalDate date) {
        List<BookingInfo> allBookings = loadAllBookings();
        allBookings.removeIf(b -> b.getHotelName().equals(hotelName) &&
                b.getFloor() == floor && b.getRoom() == room && b.getDate().equals(date));
        saveAllBookings(allBookings);
    }
    public static Map<LocalDate, Boolean> loadBookingStatus(String hotelName, int floor, int room) {
        Map<LocalDate, Boolean> map = new HashMap<>();
        for (BookingInfo b : loadAllBookings()) {
            if (b.getHotelName().equals(hotelName) && b.getFloor() == floor && b.getRoom() == room) {
                map.put(b.getDate(), true);
            }
        }
        return map;
    }
    public static BookingInfo getBookingInfo(String hotelName, int floor, int room, LocalDate date) {
        for (BookingInfo b : loadAllBookings()) {
            if (b.getHotelName().equals(hotelName) && b.getFloor() == floor &&
                    b.getRoom() == room && b.getDate().equals(date)) {
                return b;
            }
        }
        return null;
    }
    public static List<BookingInfo> loadBookingsByPhone(String phone) {
        List<BookingInfo> result = new ArrayList<>();
        if (phone == null || phone.trim().isEmpty()) return result;
        for (BookingInfo b : loadAllBookings()) {
            if (b.getPhone().equals(phone)) result.add(b);
        }
        return result;
    }
}