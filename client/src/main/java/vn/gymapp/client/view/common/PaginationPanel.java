package vn.gymapp.client.view.common;

import java.awt.*;
import java.util.*;
import javax.swing.*;

final class PaginationPanel extends JPanel {
    PaginationPanel(JLabel rowCount, JButton previous, JLabel position, JButton next) {
        super(new BorderLayout());
        setOpaque(false);
        add(rowCount, BorderLayout.WEST);
        JPanel controls = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.add(previous);
        controls.add(position);
        controls.add(next);
        add(controls, BorderLayout.EAST);
    }
}
