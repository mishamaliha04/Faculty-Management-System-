package FacultyManagementSystem;

import javax.swing.*;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.*;
import java.util.function.Consumer;

public class ButtonEditor extends DefaultCellEditor {
    protected JButton button;
    private String label;
    private boolean isPushed;
    private Consumer<Integer> action;

    public ButtonEditor(JCheckBox checkBox, String label, Consumer<Integer> action) {
        super(checkBox);
        this.label = label;
        this.action = action;
        button = new JButton();
        button.setOpaque(true);
        button.setText(label);
        button.setForeground(Color.WHITE);
        if (label.equalsIgnoreCase("Edit")) {
            button.setBackground(Color.BLUE);
        } else {
            button.setBackground(Color.RED);
        }

        button.addActionListener(e -> {
            fireEditingStopped();
            if (action != null) {
                action.accept(currentRow);
            }
        });
    }

    private int currentRow;

    public Component getTableCellEditorComponent(JTable table, Object value,
                                                 boolean isSelected, int row, int column) {
        currentRow = row;
        return button;
    }

    public Object getCellEditorValue() {
        return label;
    }

    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }

    protected void fireEditingStopped() {
        super.fireEditingStopped();
    }
}
