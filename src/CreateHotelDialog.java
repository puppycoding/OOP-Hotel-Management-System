import javax.swing.*;
import java.awt.*;

public class CreateHotelDialog {
    public static void showDialog(JFrame parent, HotelManager manager){
        JTextField nameField = new JTextField(10);
        JTextField floorsField = new JTextField(5);
        JTextField roomsPerFloorField = new JTextField(5);

        JPanel panel = new JPanel(new GridLayout(3,2,5,5));
        panel.add(new JLabel("Hotel Name:")); panel.add(nameField);
        panel.add(new JLabel("Floors:")); panel.add(floorsField);
        panel.add(new JLabel("Rooms/Floor:")); panel.add(roomsPerFloorField);

        int result = JOptionPane.showConfirmDialog(parent, panel, "Create Hotel", JOptionPane.OK_CANCEL_OPTION);

        if(result == JOptionPane.OK_OPTION){
            String name = nameField.getText().trim();
            if(name.isEmpty()){
                JOptionPane.showMessageDialog(parent,"Hotel name cannot be empty.","Error",JOptionPane.ERROR_MESSAGE);
                return;
            }
            try{
                int floors = Integer.parseInt(floorsField.getText());
                int rooms = Integer.parseInt(roomsPerFloorField.getText());
                if(floors<=0 || rooms<=0) throw new NumberFormatException();
                Hotel hotel = new Hotel(name, floors, rooms);
                manager.addHotel(hotel);
                JOptionPane.showMessageDialog(parent,"Hotel created!","Success",JOptionPane.INFORMATION_MESSAGE);
            } catch(NumberFormatException e){
                JOptionPane.showMessageDialog(parent,"Enter valid numbers","Error",JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
