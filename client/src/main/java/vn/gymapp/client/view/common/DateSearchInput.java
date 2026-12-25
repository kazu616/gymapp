package vn.gymapp.client.view.common;

import java.awt.*;
import java.time.*;
import java.time.format.*;
import javax.swing.*;

public final class DateSearchInput extends JPanel {
    private static final DateTimeFormatter FORMAT=DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final JTextField input=Theme.input(new JTextField(10));
    private final JPopupMenu popup=new JPopupMenu();
    private final JPanel days=Theme.panel(new GridLayout(0,7,3,3));
    private final JComboBox<Integer> month=new JComboBox<>();
    private final JComboBox<Integer> year=new JComboBox<>();
    private YearMonth shown=YearMonth.now();
    private boolean rendering;

    public DateSearchInput(String initial,String accessibleName) {
        super(new BorderLayout(4,0));setOpaque(false);
        input.getAccessibleContext().setAccessibleName(accessibleName);
        input.setToolTipText("Chọn trên lịch hoặc nhập ngày theo dạng dd/mm/yyyy");
        if(!initial.isBlank()) {
            try {input.setText(LocalDate.parse(initial.substring(0,10)).format(FORMAT));}
            catch(DateTimeException|IndexOutOfBoundsException ignored){input.setText(initial);}
        }
        add(input,BorderLayout.CENTER);
        JButton open = Theme.button("",false);
        open.setIcon(new MonthPicker.CalendarIcon());
        open.setToolTipText("Chọn ngày");
        open.getAccessibleContext().setAccessibleName("Chọn "+accessibleName);
        open.addActionListener(e->{
            try {if(!input.getText().isBlank())shown=YearMonth.from(LocalDate.parse(value()));}catch(DateTimeException ignored){}
            render();popup.show(open,0,open.getHeight()+4);
        });
        add(open,BorderLayout.EAST);
        JPanel calendar = Theme.panel(new BorderLayout(0,8));calendar.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        calendar.setOpaque(true);calendar.setBackground(Theme.WHITE);
        JPanel navigation = Theme.panel(new FlowLayout(FlowLayout.CENTER,4,0));
        JButton back = Theme.button("‹",false);JButton next = Theme.button("›",false);
        back.addActionListener(e->{if(shown.isAfter(YearMonth.of(1900,1))){shown=shown.minusMonths(1);render();}});
        next.addActionListener(e->{if(shown.isBefore(YearMonth.of(2200,12))){shown=shown.plusMonths(1);render();}});
        for(int i=1;i<=12;i++)month.addItem(i);
        for(int i=1900;i<=2200;i++)year.addItem(i);
        month.addActionListener(e->selectMonth());year.addActionListener(e->selectMonth());
        navigation.add(back);navigation.add(month);navigation.add(year);navigation.add(next);
        calendar.add(navigation,BorderLayout.NORTH);calendar.add(days,BorderLayout.CENTER);
        JPanel footer = Theme.panel(new FlowLayout(FlowLayout.RIGHT,5,0));
        JButton today = Theme.button("Hôm nay",false);today.addActionListener(e->select(LocalDate.now()));
        JButton clear = Theme.button("Xóa ngày",false);clear.addActionListener(e->{input.setText("");popup.setVisible(false);});
        footer.add(clear);footer.add(today);calendar.add(footer,BorderLayout.SOUTH);
        popup.setBorder(BorderFactory.createLineBorder(Theme.LINE));popup.add(calendar);
    }
    String value() {
        String text=input.getText().strip();if(text.isEmpty())return "";
        LocalDate date=text.contains("/")?LocalDate.parse(text,FORMAT):LocalDate.parse(text);
        return date.toString();
    }
    private void selectMonth() {
        if(rendering || month.getSelectedItem()==null || year.getSelectedItem()==null)return;
        shown=YearMonth.of((Integer)year.getSelectedItem(),(Integer)month.getSelectedItem());render();
    }
    private void select(LocalDate date){input.setText(date.format(FORMAT));popup.setVisible(false);}
    private void render() {
        rendering=true;month.setSelectedItem(shown.getMonthValue());year.setSelectedItem(shown.getYear());rendering=false;
        days.removeAll();
        for(String name:new String[]{"T2","T3","T4","T5","T6","T7","CN"}) {
            JLabel label = Theme.label(name,12,Font.BOLD,Theme.MUTED);label.setHorizontalAlignment(SwingConstants.CENTER);days.add(label);
        }
        LocalDate selected=null;try{String val=value();if(!val.isEmpty())selected=LocalDate.parse(val);}catch(DateTimeException ignored){}
        int leading=shown.atDay(1).getDayOfWeek().getValue()-1;
        for(int i=0;i<42;i++) {
            int day=i-leading+1;
            if(day<1 || day>shown.lengthOfMonth()){days.add(new JLabel());continue;}
            LocalDate date=shown.atDay(day);JButton button = Theme.button(Integer.toString(day),date.equals(selected));
            button.addActionListener(e->select(date));days.add(button);
        }
        days.revalidate();days.repaint();popup.pack();
    }
}
