import javax.swing.*;
import java.awt.*;

public class RoomSettingDialog {
    private JDialog dialog;
    private HotelManager manager;
    private Hotel hotel;
    private JFrame parent;

    public RoomSettingDialog(JFrame parent, HotelManager manager, Hotel hotel){
        this.parent = parent;
        this.manager = manager;
        this.hotel = hotel;
    }

    public void showDialog(){
        dialog = new JDialog(parent, hotel.getName() + " - Rooms", true);
        dialog.setSize(600, 400);
        dialog.setLayout(new BorderLayout());

        int floors = hotel.getFloors();
        int roomsPerFloor = hotel.getRoomsPerFloor();

        JPanel gridPanel = new JPanel(new GridLayout(floors, roomsPerFloor, 5, 5));
        JToggleButton[][] roomButtons = new JToggleButton[floors][roomsPerFloor];

        for(int f = floors-1; f >=0; f--){
            for(int r = 0; r < roomsPerFloor; r++){
                Room room = hotel.getRoom(f,r);
                JToggleButton btn = new JToggleButton(
                        "<html>F"+(f+1)+"R"+(r+1)+"<br>"+room.getType()+" [฿"+room.getPrice()+"]</html>");
                btn.setBackground(room.getColor());
                btn.setOpaque(true);
                roomButtons[f][r] = btn;
                gridPanel.add(btn);
            }
        }

        JPanel bottomPanel = new JPanel();
        JButton setBtn = new JButton("Set Room Info");
        JButton confirmBtn = new JButton("Confirm");

        bottomPanel.add(setBtn);
        bottomPanel.add(confirmBtn);

        dialog.add(new JScrollPane(gridPanel), BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(parent);

        // ปุ่มแก้ไขห้อง
        setBtn.addActionListener(e -> setRoomInfo(roomButtons));

        // ปุ่ม Confirm ปิดหน้าต่าง
        confirmBtn.addActionListener(e -> {
            manager.saveHotels();
            dialog.dispose();
        });

        dialog.setVisible(true);
    }

    private void setRoomInfo(JToggleButton[][] roomButtons){
        JTextField typeField = new JTextField(10);
        JTextField priceField = new JTextField(10);
        JButton colorBtn = new JButton("Choose Color");
        JLabel colorLabel = new JLabel("No color selected");
        final Color[] selectedColor = {null};

        colorBtn.addActionListener(ev -> {
            Color c = JColorChooser.showDialog(dialog,"Choose Room Color", Color.LIGHT_GRAY);
            if(c != null){
                selectedColor[0] = c;
                colorLabel.setOpaque(true);
                colorLabel.setBackground(c);
                colorLabel.setText("Selected");
            }
        });

        JPanel inputPanel = new JPanel(new GridLayout(3,2,5,5));
        inputPanel.add(new JLabel("Room Type:"));
        inputPanel.add(typeField);
        inputPanel.add(new JLabel("Price (฿):"));
        inputPanel.add(priceField);
        inputPanel.add(colorBtn);
        inputPanel.add(colorLabel);

        int res = JOptionPane.showConfirmDialog(dialog, inputPanel, "Set Room Info", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if(res == JOptionPane.OK_OPTION){
            int floors = hotel.getFloors();
            int roomsPerFloor = hotel.getRoomsPerFloor();

            for(int f=0; f<floors; f++){
                for(int r=0; r<roomsPerFloor; r++){
                    if(roomButtons[f][r].isSelected()){
                        Room room = hotel.getRoom(f,r);
                        String type = typeField.getText().trim();
                        String priceText = priceField.getText().trim();

                        if(!type.isEmpty()) room.setType(type);
                        if(!priceText.isEmpty()){
                            try{
                                room.setPrice(Double.parseDouble(priceText));
                            } catch(NumberFormatException ex){}
                        }
                        if(selectedColor[0]!=null) room.setColor(selectedColor[0]);

                        roomButtons[f][r].setText("<html>F"+(f+1)+"R"+(r+1)+"<br>"+room.getType()+" [฿"+room.getPrice()+"]</html>");
                        roomButtons[f][r].setBackground(room.getColor());
                        roomButtons[f][r].setSelected(false);
                    }
                }
            }

            manager.saveHotels(); // บันทึกทันที
        }
    }
}
