import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Locale;

public class CalendarPanel extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JLabel monthLabel;
    private YearMonth currentMonth;
    private Map<LocalDate, Boolean> bookingStatus;
    private final Set<LocalDate> selectedDates = new HashSet<>();
    private final Set<LocalDate> cancelDates = new HashSet<>();

    private final String hotelName;
    private final int floor, room;
    private final double pricePerDay;
    private final String[] columns = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

    private final JFrame parentFrame;

    public CalendarPanel(JFrame parent, String hotelName, int floor, int room, double pricePerDay) {
        this.parentFrame = parent;
        this.hotelName = hotelName;
        this.floor = floor;
        this.room = room;
        this.pricePerDay = pricePerDay;

        setTitle("Booking Calendar - " + hotelName + " F" + (floor + 1) + "R" + room);
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(parent);

        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        bookingStatus = BookingFileManager.loadBookingStatus(hotelName, floor, room);

        JPanel headerPanel = new JPanel(new BorderLayout());
        JButton prevButton = new JButton("<");
        JButton nextButton = new JButton(">");
        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        headerPanel.add(prevButton, BorderLayout.WEST);
        headerPanel.add(monthLabel, BorderLayout.CENTER);
        headerPanel.add(nextButton, BorderLayout.EAST);

        model = new DefaultTableModel(null, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(50);
        table.setDefaultRenderer(Object.class, new CalendarCellRenderer());
        table.setCellSelectionEnabled(false);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton bookButton = new JButton("Book Selected");
        JButton cancelButton = new JButton("Cancel Booking");
        JButton closeButton = new JButton("Close");
        bottomPanel.add(bookButton);
        bottomPanel.add(cancelButton);
        bottomPanel.add(closeButton);

        add(headerPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        prevButton.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            populateCalendar();
        });

        nextButton.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            populateCalendar();
        });

        closeButton.addActionListener(e -> closeCalendar());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeCalendar();
            }
        });

        bookButton.addActionListener(e -> bookSelectedDates());
        cancelButton.addActionListener(e -> cancelBooking());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0 || col < 0) return;

                Object value = table.getValueAt(row, col);
                if (value instanceof Integer) {
                    int day = (Integer) value;
                    LocalDate date = currentMonth.atDay(day);

                    if (bookingStatus.getOrDefault(date, false)) {
                        if (cancelDates.contains(date)) cancelDates.remove(date);
                        else cancelDates.add(date);
                    } else {
                        if (selectedDates.contains(date)) selectedDates.remove(date);
                        else selectedDates.add(date);
                    }
                    table.repaint();
                }
            }
        });

        currentMonth = YearMonth.now();
        populateCalendar();
        setVisible(true);
    }

    private void closeCalendar() {
        if (parentFrame != null) {
            parentFrame.setVisible(true);
        }
        dispose();
    }

    private void populateCalendar() {
        model.setRowCount(0);
        monthLabel.setText(currentMonth.format(
                DateTimeFormatter.ofPattern("MMMM yyyy").withLocale(Locale.US)
        ));
        LocalDate firstOfMonth = currentMonth.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7;
        model.addRow(new Object[7]);
        int row = 0;
        int col = dayOfWeek;
        for (int day = 1; day <= currentMonth.lengthOfMonth(); day++) {
            model.setValueAt(day, row, col);
            col++;
            if (col > 6) {
                col = 0;
                row++;
                model.addRow(new Object[7]);
            }
        }
        while (model.getRowCount() < 6) {
            model.addRow(new Object[7]);
        }
    }

    // =================================================================
    // (แก้ไข) เมธอด bookSelectedDates() ทั้งหมด
    // =================================================================
    private void bookSelectedDates() {
        if (selectedDates.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available dates selected to book.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. สร้าง Panel สำหรับกรอกข้อมูล
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        JTextField guestNameField = new JTextField();
        JTextField phoneField = new JTextField();
        panel.add(new JLabel("Guest Name:"));
        panel.add(guestNameField);
        panel.add(new JLabel("Contact Phone:"));
        panel.add(phoneField);

        // 2. แสดง Pop-up ที่มี Panel ของเรา
        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Enter Guest Details for " + selectedDates.size() + " Night(s)",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        // 3. ตรวจสอบและบันทึกข้อมูล
        if (result == JOptionPane.OK_OPTION) {
            String guestName = guestNameField.getText().trim();
            String phone = phoneField.getText().trim();

            if (guestName.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Guest name and phone number cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return; // กลับไปหน้าปฏิทินโดยไม่ปิด เพื่อให้ผู้ใช้กรอกใหม่
            }

            for (LocalDate date : selectedDates) {
                BookingFileManager.BookingInfo newBooking = new BookingFileManager.BookingInfo(
                        hotelName, floor, room, date, guestName, phone, pricePerDay
                );
                BookingFileManager.addBooking(newBooking);
                bookingStatus.put(date, true);
            }

            selectedDates.clear();
            populateCalendar(); // อัปเดตปฏิทินให้แสดงวันที่จองเป็นสีแดง
            JOptionPane.showMessageDialog(this, "Selected dates booked successfully for " + guestName + "!");
        }
    }

    private void cancelBooking() {
        if (cancelDates.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No booked dates selected to cancel.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("Cancel the following bookings?\n");
        for (LocalDate d : cancelDates) {
            BookingFileManager.BookingInfo info = BookingFileManager.getBookingInfo(hotelName, floor, room, d);
            if (info != null) {
                sb.append(String.format("Date: %s, Guest: %s\n", d, info.getGuestName()));
            }
        }
        int confirm = JOptionPane.showConfirmDialog(this, sb.toString(), "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            for (LocalDate d : cancelDates) {
                BookingFileManager.cancelBooking(hotelName, floor, room, d);
                bookingStatus.put(d, false);
            }
            cancelDates.clear();
            populateCalendar();
            JOptionPane.showMessageDialog(this, "Selected bookings canceled!");
        }
    }

    private class CalendarCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            c.setBackground(Color.WHITE);
            if (value instanceof Integer) {
                int day = (Integer) value;
                LocalDate date = currentMonth.atDay(day);
                if (bookingStatus.getOrDefault(date, false)) {
                    c.setBackground(Color.RED);
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(Color.GREEN);
                    c.setForeground(Color.BLACK);
                }
                if (selectedDates.contains(date) || cancelDates.contains(date)) {
                    c.setBackground(Color.BLUE);
                    c.setForeground(Color.WHITE);
                }
                if (date.equals(LocalDate.now())) {
                    setBorder(BorderFactory.createLineBorder(Color.ORANGE, 2));
                } else {
                    setBorder(null);
                }
            } else {
                setValue("");
            }
            return c;
        }
    }
}