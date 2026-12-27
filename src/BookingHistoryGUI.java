import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BookingHistoryGUI extends JFrame {

    private JTable bookingTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    public BookingHistoryGUI() {
        setTitle("Full Booking History");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- ส่วนบน: Search Bar ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Search:"));
        JTextField searchField = new JTextField(20);
        topPanel.add(searchField);

        // --- ส่วนกลาง: ตารางแสดงข้อมูล ---
        String[] columnNames = {"Date", "Hotel", "Room", "Guest Name", "Phone", "Price"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // ทำให้ตารางแก้ไขไม่ได้
            }
        };

        bookingTable = new JTable(tableModel);
        loadBookingData(); // โหลดข้อมูลจากไฟล์ใส่ตาราง

        // ทำให้ตารางสามารถเรียงลำดับได้ (Sortable)
        sorter = new TableRowSorter<>(tableModel);
        bookingTable.setRowSorter(sorter);

        // --- การค้นหา ---
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            private void filter() {
                String text = searchField.getText();
                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        // --- ประกอบร่าง ---
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(bookingTable), BorderLayout.CENTER);

        setVisible(true);
    }

    private void loadBookingData() {
        List<BookingFileManager.BookingInfo> bookings = BookingFileManager.loadAllBookings();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

        for (BookingFileManager.BookingInfo booking : bookings) {
            Object[] row = {
                    booking.getDate().format(formatter),
                    booking.getHotelName(),
                    "F" + (booking.getFloor() + 1) + "R" + booking.getRoom(),
                    booking.getGuestName(),
                    booking.getPhone(),
                    String.format("%,.2f", booking.getPrice())
            };
            tableModel.addRow(row);
        }
    }
}