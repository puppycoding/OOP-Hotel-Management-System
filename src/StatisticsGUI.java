import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class StatisticsGUI extends JFrame {

    public StatisticsGUI() {
        StatisticsManager statsManager = new StatisticsManager();
        StatisticsManager.StatisticsDTO stats = new StatisticsManager.StatisticsDTO(statsManager);

        setTitle("Business Intelligence Dashboard");
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Poppins", Font.BOLD, 14));

        JPanel summaryPanel = createSummaryPanel(stats);
        JPanel byHotelPanel = createByHotelPanel(stats);
        JPanel byMonthPanel = createByMonthPanel(stats);

        tabbedPane.addTab("📊 Overall Summary", summaryPanel);
        tabbedPane.addTab("🏨 By Hotel", byHotelPanel);
        tabbedPane.addTab("📅 By Month", byMonthPanel);

        JButton viewHistoryButton = new JButton("View Full Booking History");
        viewHistoryButton.setFont(new Font("Poppins", Font.BOLD, 14));
        viewHistoryButton.addActionListener(e -> new BookingHistoryGUI());
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        bottomPanel.add(viewHistoryButton);

        add(tabbedPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel createSummaryPanel(StatisticsManager.StatisticsDTO stats) {
        JPanel panel = new JPanel(new GridLayout(2, 3, 20, 20));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // ---- REFACTORED CODE ----
        // เรียกใช้ StatCardPanel ที่สร้างขึ้นมาใหม่
        // โค้ดสะอาดและเข้าใจง่ายขึ้นมาก
        panel.add(new StatCardPanel("Total Revenue", String.format("฿%,.2f", stats.totalRevenue)));
        panel.add(new StatCardPanel("Total Bookings", String.valueOf(stats.totalBookings)));
        panel.add(new StatCardPanel("Avg. Revenue / Booking", String.format("฿%,.2f", stats.averageRevenuePerBooking)));
        panel.add(new StatCardPanel("Most Popular Room", stats.mostPopularRoom.replace("-", " ")));
        panel.add(new StatCardPanel("Most Popular Room Type", stats.mostPopularRoomType));
        panel.add(new StatCardPanel("Total Hotels / Rooms", stats.totalHotels + " / " + stats.totalRooms));
        // -------------------------

        return panel;
    }

    private JPanel createByHotelPanel(StatisticsManager.StatisticsDTO stats) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        String[] columnNames = {"Hotel Name", "Total Bookings", "Total Revenue"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);
        table.setFont(new Font("Poppins", Font.PLAIN, 14));
        table.setRowHeight(25);

        stats.bookingsPerHotel.forEach((hotelName, bookingCount) -> {
            double revenue = stats.revenuePerHotel.getOrDefault(hotelName, 0.0);
            model.addRow(new Object[]{hotelName, bookingCount, String.format("%,.2f", revenue)});
        });

        table.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createByMonthPanel(StatisticsManager.StatisticsDTO stats) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        String[] columnNames = {"Month", "Total Bookings", "Total Revenue"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);
        table.setFont(new Font("Poppins", Font.PLAIN, 14));
        table.setRowHeight(25);

        List<String> monthOrder = Arrays.asList("JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE", "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER");
        for (String month : monthOrder) {
            long bookingCount = stats.bookingsByMonth.getOrDefault(month, 0L);
            double revenue = stats.revenueByMonth.getOrDefault(month, 0.0);
            String formattedMonth = month.charAt(0) + month.substring(1).toLowerCase();
            model.addRow(new Object[]{formattedMonth, bookingCount, String.format("%,.2f", revenue)});
        }

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // ---- REMOVED METHOD ----
    // เมธอด createStatCard ถูกลบออกไปแล้ว เพราะเราสร้างเป็นคลาส StatCardPanel แทน
    /*
    private JPanel createStatCard(String label, String value) { ... }
    */
}