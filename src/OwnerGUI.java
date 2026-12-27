import javax.swing.*;
import java.awt.*;

public class OwnerGUI extends JFrame {
    private HotelManager manager;

    public OwnerGUI(HotelManager manager) {
        this.manager = manager;
        initialize();
    }

    private void initialize() {
        setTitle("Hotel Booking System - Owner Panel");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 240, 240));

        JLabel titleLabel = new JLabel("Hotel Management Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 22));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(titleLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 15, 15));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 80, 20, 80));
        buttonPanel.setOpaque(false);

        // ---- REFACTORED CODE ----
        // เรียกใช้ Factory เพื่อสร้างปุ่มที่มีสไตล์เหมือนกัน
        // โค้ดสั้นลงมากและไม่ต้องตั้งค่าซ้ำๆ
        JButton createBtn = ComponentFactory.createStyledButton("➕ Create Hotel");
        JButton viewBtn = ComponentFactory.createStyledButton("🏨 View & Edit Hotels");
        JButton statsBtn = ComponentFactory.createStyledButton("📊 View Statistics");
        JButton logoutBtn = ComponentFactory.createStyledButton("🚪 Logout");
        // -------------------------

        buttonPanel.add(createBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(statsBtn);
        buttonPanel.add(logoutBtn);

        add(buttonPanel, BorderLayout.CENTER);

        createBtn.addActionListener(e -> CreateHotelDialog.showDialog(this, manager));
        viewBtn.addActionListener(e -> new HotelListDialog(this, manager).showDialog());
        statsBtn.addActionListener(e -> new StatisticsGUI());
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Do you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new Login();
            }
        });

        setVisible(true);
    }
}