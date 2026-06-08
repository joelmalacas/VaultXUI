package UI;

import javax.swing.*;
import java.awt.*;

public class EntryCellRenderer extends DefaultListCellRenderer {

    @Override
    public Component getListCellRendererComponent(
            JList<?> list,
            Object value,
            int index,
            boolean isSelected,
            boolean cellHasFocus) {

        JLabel label = (JLabel) super.getListCellRendererComponent(
                list, value, index, isSelected, cellHasFocus);

        label.setBackground(new Color(35, 35, 35));
        label.setForeground(Color.WHITE);

        return label;
    }
}