import javax.swing.*;
import java.awt.*;

public class HotelListDialog {
    private JDialog dialog;
    private HotelManager manager;
    private JFrame parent;

    public HotelListDialog(JFrame parent, HotelManager manager){
        this.parent = parent;
        this.manager = manager;
    }

    public void showDialog(){
        dialog = new JDialog(parent, "Select a Hotel", true);
        dialog.setSize(400,300);
        dialog.setLayout(new BorderLayout());

        java.util.List<Hotel> hotels = manager.getHotels();
        if(hotels.isEmpty()){
            JOptionPane.showMessageDialog(parent,"No hotels created yet.","Info",JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JList<Hotel> hotelJList = new JList<>(hotels.toArray(new Hotel[0]));
        hotelJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(hotelJList);

        JPanel buttonPanel = new JPanel();
        JButton openBtn = new JButton("Open");
        JButton deleteBtn = new JButton("Delete");
        JButton backBtn = new JButton("Back");

        buttonPanel.add(openBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(backBtn);

        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(parent);

        // ปุ่ม Open
        openBtn.addActionListener(e -> {
            Hotel selected = hotelJList.getSelectedValue();
            if(selected != null){
                dialog.setVisible(false);
                new RoomSettingDialog(parent, manager, selected).showDialog(); // เรียก RoomSettingDialog
            } else {
                JOptionPane.showMessageDialog(dialog,"No hotel selected.","Error",JOptionPane.ERROR_MESSAGE);
            }
        });

        // ปุ่ม Delete
        deleteBtn.addActionListener(e -> {
            Hotel selected = hotelJList.getSelectedValue();
            if(selected != null){
                int confirm = JOptionPane.showConfirmDialog(dialog,"Delete "+selected.getName()+"?","Confirm",JOptionPane.YES_NO_OPTION);
                if(confirm == JOptionPane.YES_OPTION){
                    manager.deleteHotel(selected);
                    dialog.dispose();
                    showDialog(); // Refresh
                }
            } else {
                JOptionPane.showMessageDialog(dialog,"No hotel selected.","Error",JOptionPane.ERROR_MESSAGE);
            }
        });

        // ปุ่ม Back
        backBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }
}
