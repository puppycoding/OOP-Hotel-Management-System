import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SearchBookingDialog extends JDialog {
    private JTable table;
    private BookingTableModel tableModel; // แก้ไขให้ใช้ BookingTableModel ที่แยกไฟล์ไป

    public SearchBookingDialog(JFrame parent) {
        super(parent, "Search Booking", true);
        setSize(700, 400);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 245, 245));

        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(245, 245, 245));
        JTextField phoneField = new JTextField(15);
        JButton searchBtn = new JButton("Search");
        topPanel.add(new JLabel("Phone:"));
        topPanel.add(phoneField);
        topPanel.add(searchBtn);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new BookingTableModel(); // สร้าง object จากคลาสที่แยกไป
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(245, 245, 245));
        JButton cancelBtn = new JButton("Cancel Selected");
        JButton backBtn = new JButton("Back");
        bottomPanel.add(backBtn);
        bottomPanel.add(cancelBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> {
            String phone = phoneField.getText().trim();
            if (phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a phone number", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            List<BookingFileManager.BookingInfo> rawBookings = BookingFileManager.loadBookingsByPhone(phone);
            if (rawBookings.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No bookings found for this phone", "Info", JOptionPane.INFORMATION_MESSAGE);
                tableModel.clear();
            } else {
                tableModel.setBookings(rawBookings);
            }
        });

        cancelBtn.addActionListener(e -> {
            List<BookingFileManager.BookingInfo> selected = tableModel.getSelectedBookings();
            if (selected.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select at least one booking to cancel", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel " + selected.size() + " booking(s)?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                for (BookingFileManager.BookingInfo b : selected) {
                    BookingFileManager.cancelBooking(b.getHotelName(), b.getFloor(), b.getRoom(), b.getDate());
                }
                JOptionPane.showMessageDialog(this, "Selected bookings canceled!");
                tableModel.removeBookings(selected);
            }
        });

        backBtn.addActionListener(e -> dispose());
        setLocationRelativeTo(parent);
        setVisible(true);
    }
}