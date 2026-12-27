import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 1. สร้าง object ของ WebDataPublisher
        WebDataPublisher webServer = new WebDataPublisher();

        // 2. สั่งให้ webServer เริ่มทำงาน
        // เมื่อรันคำสั่งนี้ โปรแกรมจะทำงานค้างอยู่ที่นี่เพื่อรอรับคำขอจากเบราว์เซอร์
        // และจะไม่ปิดตัวเองลงไปเหมือนก่อนหน้านี้
        webServer.startServer();

        // เราจะปิด (comment) การทำงานของ new Login() ไว้ก่อน
        // เพื่อให้โปรแกรมของเราทำหน้าที่เป็นเว็บเซิร์ฟเวอร์เพียงอย่างเดียว
        new Login();
        IndexGenerator.createAndOpenIndex();
    }
}