package FacultyManagementSystem;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;

public class ButtonRenderer extends JButton implements TableCellRenderer {
    public ButtonRenderer(String text, Color color) {
        setText(text);
        setForeground(Color.WHITE);
        setBackground(color);
        setFont(new Font("Arial", Font.BOLD, 12));
    }

    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus, int row, int column) {
        return this;
    }
}
