import javax.swing.*;
import java.awt.*;

/**
 * คลาสนี้ใช้ Factory Pattern เพื่อรวมศูนย์การสร้างและการตั้งค่า UI Components
 * ช่วยลดความซ้ำซ้อนของโค้ด (DRY - Don't Repeat Yourself) และทำให้การแก้ไขสไตล์
 * ในอนาคตทำได้ง่ายๆ ที่จุดเดียว (Encapsulation)
 */
public class ComponentFactory {

    private static final Font BUTTON_FONT = new Font("Poppins", Font.BOLD, 14);
    private static final Color BUTTON_COLOR = new Color(0x0d2c54); // Navy Blue
    private static final Color BUTTON_TEXT_COLOR = Color.WHITE;

    public static JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(BUTTON_FONT);
        btn.setBackground(BUTTON_COLOR);
        btn.setForeground(BUTTON_TEXT_COLOR);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return btn;
    }
}