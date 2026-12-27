import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * คลาสนี้เป็น UI Component สำหรับแสดงข้อมูลสถิติในรูปแบบการ์ด
 * ถูกสร้างขึ้นมาตามหลัก Reusability เพื่อให้สามารถนำไปใช้ซ้ำที่ไหนก็ได้
 * โดย Encapsulate การจัดวางและสไตล์ทั้งหมดไว้ภายในคลาสนี้
 */
public class StatCardPanel extends JPanel {

    public StatCardPanel(String label, String value) {
        super(new BorderLayout());

        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                new EmptyBorder(20, 25, 20, 25))
        );
        setBackground(Color.WHITE);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Poppins", Font.BOLD, 28));
        valueLabel.setForeground(new Color(0x0d2c54));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(new Font("Poppins", Font.PLAIN, 16));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        add(valueLabel, BorderLayout.CENTER);
        add(titleLabel, BorderLayout.SOUTH);
    }
}