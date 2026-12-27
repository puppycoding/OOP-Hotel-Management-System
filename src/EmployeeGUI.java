import javax.swing.*;
import java.awt.*;

public class EmployeeGUI extends JFrame {
    private java.util.List<Hotel> hotels; // ระบุให้ชัดเจนเพื่อเลี่ยง conflict
    private DefaultListModel<Hotel> listModel;
    private JList<Hotel> hotelList;
    private HotelManager manager;
    private String username;

    public EmployeeGUI(HotelManager manager, String username) {
        this.manager = manager;
        this.username = username;

        hotels = manager.getHotels();

        setTitle("Employee Dashboard - Welcome, " + username);
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 245, 245));

        JLabel titleLabel = new JLabel("Employee Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Verdana", Font.BOLD, 20));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        if (hotels != null && !hotels.isEmpty()) {
            hotels.forEach(listModel::addElement);
        }
        hotelList = new JList<>(listModel);
        hotelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hotelList.setFont(new Font("Arial", Font.PLAIN, 16));
        add(new JScrollPane(hotelList), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(245, 245, 245));

        JButton bookingBtn = new JButton("Booking");
        bookingBtn.setBackground(new Color(70, 130, 180));
        bookingBtn.setForeground(Color.WHITE);
        bookingBtn.setOpaque(true);
        bookingBtn.setBorderPainted(false);
        bookingBtn.setFont(new Font("Arial", Font.BOLD, 16));
        bookingBtn.setFocusPainted(false);
        bookingBtn.setPreferredSize(new Dimension(140, 40));
        bookingBtn.addActionListener(e -> {
            Hotel selectedHotel = hotelList.getSelectedValue();
            if (selectedHotel != null) {
                selectRoomForBooking(selectedHotel);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a hotel.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton searchBtn = new JButton("Search Booking");
        searchBtn.setBackground(new Color(34, 139, 34));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setOpaque(true);
        searchBtn.setBorderPainted(false);
        searchBtn.setFont(new Font("Arial", Font.BOLD, 16));
        searchBtn.setFocusPainted(false);
        searchBtn.setPreferredSize(new Dimension(180, 40));

        // ---- REFACTORED CODE ----
        // เรียกใช้ Dialog จากคลาสที่แยกออกไป
        searchBtn.addActionListener(e -> new SearchBookingDialog(this));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(178, 34, 34));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setOpaque(true);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 16));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setPreferredSize(new Dimension(140, 40));
        logoutBtn.addActionListener(e -> {
            dispose();
            new Login();
        });

        bottomPanel.add(bookingBtn);
        bottomPanel.add(searchBtn);
        bottomPanel.add(logoutBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void selectRoomForBooking(Hotel hotel) {
        new RoomSelectionPanel(hotel, "Booking", this.username);
        this.dispose();
    }

    // ---- REMOVED INNER CLASSES ----
    // โค้ดของ SearchBookingDialog และ BookingTableModel ถูกลบออกจากไฟล์นี้ทั้งหมด
}