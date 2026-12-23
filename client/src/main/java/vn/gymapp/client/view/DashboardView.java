package vn.gymapp.client.view;

import java.awt.*;
import java.util.*;
import javax.swing.*;
import vn.gymapp.client.model.SessionUser;
import vn.gymapp.client.service.ClientServices;
import vn.gymapp.client.view.common.Theme;

final class DashboardView extends JPanel {
    private final Navigation navigation;

    DashboardView(Window window, ClientServices services, SessionUser user) {
        super(new BorderLayout());
        JPanel menu = new JPanel();
        add(createSidebar(menu), BorderLayout.WEST);
        JPanel main = new JPanel(new BorderLayout());
        main.add(new DashboardHeader(window, services, user), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0,18));
        body.setBorder(BorderFactory.createEmptyBorder(20,24,24,24));
        JLabel title = Theme.label("",31,Font.BOLD,Theme.INK);
        body.add(title,BorderLayout.NORTH);
        CardLayout layout = new CardLayout();
        JPanel cards = Theme.panel(layout);
        body.add(cards,BorderLayout.CENTER);
        main.add(body,BorderLayout.CENTER);
        add(main,BorderLayout.CENTER);
        navigation = new Navigation(menu, cards, layout, title);
        new WorkspaceMenu(window, services, navigation).build(user);
    }

    private JPanel createSidebar(JPanel menu) {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(205,0));
        sidebar.setBackground(Theme.NAV);
        JLabel brand = Theme.label("GymApp",26,Font.BOLD,Theme.WHITE);
        brand.setBorder(BorderFactory.createEmptyBorder(22,20,17,10));
        sidebar.add(brand,BorderLayout.NORTH);
        menu.setLayout(new BoxLayout(menu,BoxLayout.Y_AXIS));
        menu.setBackground(Theme.NAV);
        menu.setBorder(BorderFactory.createEmptyBorder(3,10,8,10));
        JScrollPane navScroll = Theme.scroll(menu);
        navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        navScroll.getViewport().setBackground(Theme.NAV);
        sidebar.add(navScroll,BorderLayout.CENTER);
        return sidebar;
    }

    void openFirst() {
        navigation.openFirst();
    }

    void invalidateData() {
        navigation.invalidateData();
    }
}
