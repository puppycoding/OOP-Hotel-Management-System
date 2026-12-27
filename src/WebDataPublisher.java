import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class WebDataPublisher {

    public void startServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
            server.createContext("/api/hotels", new HotelsHandler());
            server.createContext("/api/hotel-details/", new HotelDetailsHandler());
            server.setExecutor(null);
            server.start();
            System.out.println(">>> Web Server is running. API available at http://localhost:8080/ <<<");
        } catch (IOException e) {
            System.err.println("!!! Could not start server: " + e.getMessage());
        }
    }

    static class HotelsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            HotelManager manager = new HotelManager();
            ArrayList<Hotel> hotels = manager.getHotels();
            List<HotelInfo> hotelInfos = new ArrayList<>();
            for (int i = 0; i < hotels.size(); i++) {
                Hotel hotel = hotels.get(i);
                // (ใหม่) เพิ่ม URL รูปภาพโรงแรม (คุณสามารถเปลี่ยน URL ตรงนี้ได้)
                String imageUrl = (i % 2 == 0)
                        ? "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4"
                        : "https://images.unsplash.com/photo-1564501049412-61c2a3083791";
                hotelInfos.add(new HotelInfo(hotel.getName(), hotel.getFloors(), hotel.getRoomsPerFloor(), imageUrl));
            }
            sendJsonResponse(exchange, hotelInfos);
        }
    }

    static class HotelDetailsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            if (parts.length < 5) { sendError(exchange, 400, "Bad Request"); return; }
            String hotelName = URLDecoder.decode(parts[3], StandardCharsets.UTF_8);

            if (parts.length == 5 && parts[4].equals("rooms")) {
                handleGetRooms(exchange, hotelName);
                return;
            }
            if (parts.length == 8 && parts[4].equals("room") && parts[7].equals("status")) {
                try {
                    int floor = Integer.parseInt(parts[5]);
                    int roomNumber = Integer.parseInt(parts[6]);
                    handleGetBookingStatus(exchange, hotelName, floor, roomNumber);
                } catch (NumberFormatException e) { sendError(exchange, 400, "Invalid floor or room number"); }
                return;
            }
            sendError(exchange, 404, "Not Found");
        }

        private void handleGetRooms(HttpExchange exchange, String hotelName) throws IOException {
            HotelManager manager = new HotelManager();
            Hotel hotel = manager.findHotelByName(hotelName);
            if (hotel == null) { sendError(exchange, 404, "Hotel not found"); return; }
            List<RoomInfo> roomInfos = new ArrayList<>();
            for (int f = 0; f < hotel.getFloors(); f++) {
                for (int r = 0; r < hotel.getRoomsPerFloor(); r++) {
                    Room room = hotel.getRoom(f, r);
                    if (room != null) {
                        // (ใหม่) เพิ่ม URL รูปภาพสำหรับห้องพักแต่ละประเภท
                        String roomImageUrl = getRoomImageUrl(room.getType());
                        roomInfos.add(new RoomInfo(room.getType(), room.getPrice(), room.getFloor() + 1, room.getNumber(), roomImageUrl));
                    }
                }
            }
            sendJsonResponse(exchange, roomInfos);
        }

        // (ใหม่) เมธอดสำหรับเลือกว่าจะใช้รูปไหนสำหรับห้องประเภทต่างๆ
        private String getRoomImageUrl(String roomType) {
            switch (roomType.toLowerCase()) {
                case "deluxe":
                    return "https://images.unsplash.com/photo-1611892440504-42a792e24d32";
                case "suite":
                    return "https://images.unsplash.com/photo-1631049307264-da0ec9d70304";
                case "standard":
                default:
                    return "https://images.unsplash.com/photo-1568495248636-6432b97bd949";
            }
        }

        private void handleGetBookingStatus(HttpExchange exchange, String hotelName, int floor, int roomNumber) throws IOException {
            Map<LocalDate, Boolean> bookingStatus = BookingFileManager.loadBookingStatus(hotelName, floor - 1, roomNumber);
            List<String> bookedDates = bookingStatus.entrySet().stream()
                    .filter(Map.Entry::getValue)
                    .map(entry -> entry.getKey().toString())
                    .collect(Collectors.toList());
            sendJsonResponse(exchange, bookedDates);
        }
    }

    private static void sendJsonResponse(HttpExchange exchange, Object data) throws IOException {
        String jsonResponse = new Gson().toJson(data);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(200, jsonResponse.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(jsonResponse.getBytes()); }
    }

    private static void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        exchange.sendResponseHeaders(statusCode, message.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(message.getBytes()); }
    }

    // (ใหม่) อัปเดต DTOs ให้มี imageUrl
    private static class HotelInfo {
        String name; int floors; int roomsPerFloor; String imageUrl;
        HotelInfo(String name, int floors, int roomsPerFloor, String imageUrl) {
            this.name = name; this.floors = floors; this.roomsPerFloor = roomsPerFloor; this.imageUrl = imageUrl;
        }
    }
    private static class RoomInfo {
        String type; double price; int floor; int number; String imageUrl;
        RoomInfo(String type, double price, int floor, int number, String imageUrl) {
            this.type = type; this.price = price; this.floor = floor; this.number = number; this.imageUrl = imageUrl;
        }
    }
}