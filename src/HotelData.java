import java.io.*;
import java.awt.Color;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HotelData {
    private static final String FILE_NAME = "Hotels.txt";

    // Map เก็บสถานะการจอง: key = "hotelName-floor-room", value = Map<LocalDate, Boolean>
    private static Map<String, Map<LocalDate, Boolean>> bookingMap = new HashMap<>();

    public static ArrayList<Hotel> loadHotels() {
        ArrayList<Hotel> hotels = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return hotels;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while((line = br.readLine()) != null){
                String[] parts = line.split("\\|");
                if(parts.length < 4) continue;
                String name = parts[0];
                int floors = Integer.parseInt(parts[1]);
                int roomsPerFloor = Integer.parseInt(parts[2]);
                Hotel hotel = new Hotel(name, floors, roomsPerFloor);
                String roomsData = parts[3];
                if(!roomsData.isEmpty()){
                    String[] roomsArray = roomsData.split(";");
                    int index=0;
                    for(int f=0; f<floors; f++){
                        for(int r=0; r<roomsPerFloor; r++){
                            if(index>=roomsArray.length) break;
                            String[] roomParts = roomsArray[index].split(",");
                            if(roomParts.length>=3){
                                hotel.getRoom(f,r).setType(roomParts[0]);
                                hotel.getRoom(f,r).setPrice(Double.parseDouble(roomParts[1]));
                                hotel.getRoom(f,r).setColor(new Color(Integer.parseInt(roomParts[2])));
                            }
                            index++;
                        }
                    }
                }
                hotels.add(hotel);
            }
        } catch (IOException e) { e.printStackTrace(); }

        return hotels;
    }

    public static void saveHotels(List<Hotel> hotels){
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))){
            for(Hotel hotel: hotels){
                StringBuilder sb = new StringBuilder();
                sb.append(hotel.getName()).append("|")
                        .append(hotel.getFloors()).append("|")
                        .append(hotel.getRoomsPerFloor()).append("|");
                for(int f=0; f<hotel.getFloors(); f++){
                    for(int r=0; r<hotel.getRoomsPerFloor(); r++){
                        Room room = hotel.getRoom(f,r);
                        sb.append(room.getType()).append(",")
                                .append(room.getPrice()).append(",")
                                .append(room.getColor().getRGB()).append(";");
                    }
                }
                bw.write(sb.toString());
                bw.newLine();
            }
        } catch(IOException e){ e.printStackTrace(); }
    }

    // ดึงสถานะการจอง
    public static Map<LocalDate, Boolean> getBookingStatus(String hotelName, int floor, int room){
        return bookingMap.computeIfAbsent(hotelName + "-" + floor + "-" + room, k -> new HashMap<>());
    }

    // บันทึกสถานะการจอง
    public static void saveBookingStatus(String hotelName, int floor, int room, Map<LocalDate, Boolean> status){
        bookingMap.put(hotelName + "-" + floor + "-" + room, status);
    }
}
