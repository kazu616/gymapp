package vn.gymapp.client.view;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.*;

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
        var heading=Theme.label(name,12,Font.BOLD,new java.awt.Color(0xA8B8DB));
        heading.setBorder(BorderFactory.createEmptyBorder(10,11,5,2));
        heading.setAlignmentX(0);
        sidebar.add(heading);
    }

    void add(String name,JPanel screen) {
        var button=Theme.button(name,Theme.NAV,Theme.NAV_TEXT,null);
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
            if(screen instanceof CatalogView catalog) catalog.ensureLoaded();
            if(screen instanceof ReportView report) report.ensureLoaded();
            if(screen instanceof PaymentHistory payments) payments.reload();
            if(screen instanceof BranchProfile branch) branch.ensureLoaded();
            if(screen instanceof DayPassView passes) passes.ensureLoaded();
            if(screen instanceof WorkAttendanceView attendance)attendance.reload();
        });
    }

    void openFirst() { if(first!=null) first.doClick(0); }
}
