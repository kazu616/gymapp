package vn.gymapp.client.view;

import java.awt.*;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.*;
import javax.swing.*;
import vn.gymapp.client.view.common.BaseTableView;
import vn.gymapp.client.view.common.ScreenLifecycle;
import vn.gymapp.client.view.common.Theme;

final class Navigation {
    private final JPanel sidebar;
    private final JPanel cards;
    private final CardLayout layout;
    private final JLabel title;
    private JButton first;
    private JButton selected;

    Navigation(JPanel sidebar,JPanel cards,CardLayout layout,JLabel title) {
        this.sidebar=sidebar;
        this.cards=cards;
        this.layout=layout;
        this.title=title;
    }

    void group(String name) {
        JLabel heading = Theme.label(name,12,Font.BOLD,new java.awt.Color(0xA8B8DB));
        heading.setBorder(BorderFactory.createEmptyBorder(10,11,5,2));
        heading.setAlignmentX(0);
        sidebar.add(heading);
    }

    void add(BaseTableView screen) {
        add(screen.title(), screen);
    }

    void add(String name,JPanel screen) {
        JButton button = Theme.button(name,Theme.NAV,Theme.NAV_TEXT,null);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE,36));
        button.setAlignmentX(0);
        sidebar.add(button);
        cards.add(screen,name);
        if(first==null) first=button;
        button.addActionListener(e->{
            if(selected!=null) {
                selected.setBackground(Theme.NAV);
                selected.setForeground(Theme.NAV_TEXT);
            }
            selected=button;
            button.setBackground(Theme.NAV_ACTIVE);
            button.setForeground(Theme.WHITE);
            title.setText(name);
            layout.show(cards,name);
            if (screen instanceof ScreenLifecycle view) view.onOpen();
        });
    }

    void invalidateData() {
        for (Component screen : cards.getComponents()) {
            if (screen instanceof ScreenLifecycle view) view.invalidateData();
        }
    }

    void openFirst() { if(first!=null) first.doClick(0); }
}
