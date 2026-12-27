import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BookingTableModel extends AbstractTableModel {
    private final String[] columns = {"Select", "Guest", "Hotel", "Room", "Date"};
    private final List<BookingFileManager.BookingInfo> bookings = new ArrayList<>();
    private final List<Boolean> selected = new ArrayList<>();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");


    public void setBookings(List<BookingFileManager.BookingInfo> list) {
        bookings.clear();
        bookings.addAll(list);
        selected.clear();
        for (int i = 0; i < list.size(); i++) selected.add(false);
        fireTableDataChanged();
    }

    public void clear() {
        bookings.clear();
        selected.clear();
        fireTableDataChanged();
    }

    public void removeBookings(List<BookingFileManager.BookingInfo> toRemove) {
        bookings.removeAll(toRemove);
        selected.clear();
        for (int i = 0; i < bookings.size(); i++) selected.add(false);
        fireTableDataChanged();
    }

    public List<BookingFileManager.BookingInfo> getSelectedBookings() {
        List<BookingFileManager.BookingInfo> result = new ArrayList<>();
        for (int i = 0; i < bookings.size(); i++) {
            if (selected.get(i)) result.add(bookings.get(i));
        }
        return result;
    }

    @Override public int getRowCount() { return bookings.size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int column) { return columns[column]; }
    @Override public Class<?> getColumnClass(int columnIndex) { return columnIndex == 0 ? Boolean.class : String.class; }
    @Override public boolean isCellEditable(int rowIndex, int columnIndex) { return columnIndex == 0; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        BookingFileManager.BookingInfo b = bookings.get(rowIndex);
        switch (columnIndex) {
            case 0: return selected.get(rowIndex);
            case 1: return b.getGuestName();
            case 2: return b.getHotelName();
            case 3: return "F" + (b.getFloor() + 1) + "R" + b.getRoom();
            case 4: return b.getDate().format(FORMATTER);
            default: return "";
        }
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        if (columnIndex == 0) {
            selected.set(rowIndex, (Boolean) aValue);
            fireTableCellUpdated(rowIndex, columnIndex);
        }
    }
}