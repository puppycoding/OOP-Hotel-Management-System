import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class RoomSelectionPanel extends JFrame {
    private Hotel hotel;
    private String actionType;
    private String employeeUsername;

    public RoomSelectionPanel(Hotel hotel, String actionType, String employeeUsername) {
        this.hotel = hotel;
        this.actionType = actionType;
        this.employeeUsername = employeeUsername;

        setTitle(hotel.getName() + " - " + actionType);
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 245, 245));

        JLabel titleLabel = new JLabel(actionType + " - " + hotel.getName(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("Verdana", Font.BOLD, 22));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(hotel.getFloors(), hotel.getRoomsPerFloor(), 10, 10));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        gridPanel.setBackground(new Color(245, 245, 245));

        ButtonGroup group = new ButtonGroup();
        Map<JToggleButton, Room> buttonRoomMap = new HashMap<>();

        for (int f = hotel.getFloors() - 1; f >= 0; f--) {
            for (int r = 0; r < hotel.getRoomsPerFloor(); r++) {
                Room room = hotel.getRoom(f, r);
                JToggleButton roomBtn = new JToggleButton(
                        "<html>F" + (f + 1) + "R" + (r + 1) + "<br>" +
                                room.getType() + " [฿" + room.getPrice() + "]</html>"
                );
                roomBtn.setBackground(room.isOccupied() ? Color.RED : room.getColor());
                roomBtn.setForeground(Color.BLACK);
                roomBtn.setOpaque(true);
                roomBtn.setFont(new Font("Arial", Font.PLAIN, 14));
                roomBtn.setFocusPainted(false);

                buttonRoomMap.put(roomBtn, room);
                group.add(roomBtn);
                gridPanel.add(roomBtn);
            }
        }

        add(new JScrollPane(gridPanel), BorderLayout.CENTER);

        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 16));
        backButton.addActionListener(e -> {
            dispose();
            new EmployeeGUI(new HotelManager(), this.employeeUsername);
        });

        JButton confirmBtn = new JButton(actionType.equals("Booking") ? "Confirm Booking" : "Check-in/Check-out");
        confirmBtn.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(new Color(245, 245, 245));
        bottomPanel.add(backButton);
        bottomPanel.add(confirmBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // ==========================================================
        // (แก้ไข) ย้าย Logic ทั้งหมดเข้ามาใน Lambda นี้
        // ==========================================================
        confirmBtn.addActionListener(e -> {
            Room selectedRoom = null;
            JToggleButton selectedButton = null;

            // 1. ค้นหาห้องและปุ่มที่ถูกเลือก
            for (Map.Entry<JToggleButton, Room> entry : buttonRoomMap.entrySet()) {
                if (entry.getKey().isSelected()) {
                    selectedRoom = entry.getValue();
                    selectedButton = entry.getKey();
                    break;
                }
            }

            // 2. ตรวจสอบว่ามีห้องถูกเลือกหรือไม่
            if (selectedRoom == null) {
                JOptionPane.showMessageDialog(this, "Please select a room first.");
                return;
            }

            // 3. ทำ Action ตามประเภท
            if (actionType.equals("Booking")) {
                setVisible(false);
                new CalendarPanel(this, hotel.getName(), selectedRoom.getFloor(), selectedRoom.getNumber(), selectedRoom.getPrice());
            } else { // Check-in / Check-out Logic
                if (!selectedRoom.isOccupied()) {
                    String name = JOptionPane.showInputDialog(this, "Enter guest name:");
                    String contact = JOptionPane.showInputDialog(this, "Enter contact:");
                    if (name != null && !name.trim().isEmpty() && contact != null && !contact.trim().isEmpty()){
                        selectedRoom.checkIn(name, contact);
                        if (selectedButton != null) selectedButton.setBackground(Color.RED);
                        JOptionPane.showMessageDialog(this, "Check-in completed!");
                    }
                } else {
                    int confirm = JOptionPane.showConfirmDialog(this, "Confirm check-out for this room?", "Confirm", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        selectedRoom.checkOut();
                        if (selectedButton != null) selectedButton.setBackground(selectedRoom.getColor());
                        JOptionPane.showMessageDialog(this, "Check-out completed!");
                    }
                }
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }
}