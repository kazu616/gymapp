package vn.gymapp.client.view.common;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.time.YearMonth;
import javax.swing.*;

public final class MonthPicker {
    private static final int FIRST_YEAR=1900;
    private static final int LAST_YEAR=2200;

    private final JButton trigger=Theme.button("",false);
    private final JPopupMenu popup=new JPopupMenu();
    private final JLabel heading=Theme.label("",16,Font.BOLD,Theme.INK);
    private final JButton previous=Theme.button("‹",false);
    private final JButton next=Theme.button("›",false);
    private final JButton[] months=new JButton[12];
    private YearMonth value;
    private int displayedYear;

    public MonthPicker(YearMonth initial) {
        value=initial;
        trigger.setIcon(new CalendarIcon());
        trigger.setIconTextGap(9);
        trigger.setToolTipText("Mở lịch chọn tháng báo cáo");
        trigger.addActionListener(e->open());
        updateTrigger();

        JPanel calendar = new JPanel(new BorderLayout(0,10));
        calendar.setBackground(Theme.WHITE);
        calendar.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        popup.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        popup.setBackground(Theme.WHITE);
        popup.add(calendar);

        JPanel navigation = Theme.panel(new BorderLayout(10,0));
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        describe(previous,"Năm trước");
        describe(next,"Năm sau");
        previous.addActionListener(e->showYear(displayedYear-1));
        next.addActionListener(e->showYear(displayedYear+1));
        navigation.add(previous,BorderLayout.WEST);
        navigation.add(heading,BorderLayout.CENTER);
        navigation.add(next,BorderLayout.EAST);
        calendar.add(navigation,BorderLayout.NORTH);

        JPanel grid = Theme.panel(new GridLayout(4,3,6,6));
        for(int i=0;i<months.length;i++) {
            int month=i+1;
            JButton button = Theme.button("Tháng "+month,false);
            button.addActionListener(e->select(YearMonth.of(displayedYear,month)));
            months[i]=button;
            grid.add(button);
        }
        calendar.add(grid,BorderLayout.CENTER);
        JButton current = Theme.button("Tháng này",false);
        current.addActionListener(e->select(YearMonth.now()));
        calendar.add(current,BorderLayout.SOUTH);
        showYear(value.getYear());
    }

    public JButton button() { return trigger; }
    public YearMonth value() { return value; }

    private void open() {
        showYear(value.getYear());
        popup.show(trigger,0,trigger.getHeight()+5);
        months[value.getMonthValue()-1].requestFocusInWindow();
    }

    private void showYear(int year) {
        displayedYear=year;
        heading.setText("Năm "+year);
        previous.setEnabled(year>FIRST_YEAR);
        next.setEnabled(year<LAST_YEAR);
        for(int i=0;i<months.length;i++) {
            JButton button = months[i];
            boolean selected=value.getYear()==year && value.getMonthValue()==i+1;
            button.setBackground(selected?Theme.BRAND:Theme.WHITE);
            button.setForeground(selected?Theme.WHITE:Theme.INK);
            button.getAccessibleContext().setAccessibleName("Tháng "+(i+1)+", năm "+year);
        }
    }

    private void select(YearMonth period) {
        value=period;
        updateTrigger();
        popup.setVisible(false);
        trigger.requestFocusInWindow();
    }

    private void updateTrigger() {
        String text="Tháng "+value.getMonthValue()+"/"+value.getYear();
        trigger.setText(text+"  ▾");
        trigger.getAccessibleContext().setAccessibleName("Chọn tháng báo cáo, đang chọn "+text);
    }

    private static void describe(JButton button,String label) {
        button.setToolTipText(label);
        button.getAccessibleContext().setAccessibleName(label);
    }

    private static final class CalendarIcon implements Icon {
        @Override public int getIconWidth() { return 16; }
        @Override public int getIconHeight() { return 16; }

        @Override public void paintIcon(Component component,Graphics graphics,int x,int y) {
            Graphics icon=graphics.create(x,y,getIconWidth(),getIconHeight());
            icon.setColor(component.isEnabled()?Theme.BRAND:Theme.MUTED);
            icon.drawRoundRect(1,3,13,11,3,3);
            icon.drawLine(1,7,14,7);
            icon.drawLine(5,1,5,5);
            icon.drawLine(10,1,10,5);
            icon.fillRect(5,10,2,2);
            icon.fillRect(9,10,2,2);
            icon.dispose();
        }
    }
}
