package vn.gymapp.client.view;

import java.awt.*;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import vn.gymapp.client.service.GymService;

final class WorkAttendanceView extends JPanel {
    private final Window owner;
    private final GymService service;
    private final MonthPicker month=new MonthPicker(YearMonth.now());
    private final JLabel status=Theme.label("Đang tải chấm công…",21,Font.BOLD,Theme.INK);
    private final JLabel profile=Theme.label(" ",14,Font.PLAIN,Theme.MUTED);
    private final JLabel shift=Theme.label(" ",14,Font.PLAIN,Theme.MUTED);
    private final JButton clock=Theme.button("Chấm công",true);
    private final JButton fetch=Theme.button("Xem lịch sử",false);
    private final JTable records=new JTable();
    private long revision;

    WorkAttendanceView(Window owner,GymService service) {
        super(new BorderLayout(0,16));setOpaque(false);this.owner=owner;this.service=service;
        var current=Theme.card(new BorderLayout(16,0));
        var summary=Theme.panel(new GridLayout(0,1,0,8));
        summary.add(status);summary.add(profile);summary.add(shift);
        current.add(summary,BorderLayout.CENTER);
        var action=Theme.panel(new FlowLayout(FlowLayout.RIGHT,0,0));action.add(clock);
        current.add(action,BorderLayout.EAST);add(current,BorderLayout.NORTH);
        clock.setEnabled(false);
        clock.addActionListener(e->owner.run(service::clock,result->{
            if(result.path("action").asText().equals("IGNORED"))owner.message("Vừa ghi nhận chấm công, vui lòng chờ trước khi chấm lại.");
            reload();
        },clock));
        var history=Theme.card(new BorderLayout(0,14));
        var heading=Theme.panel(new BorderLayout(10,0));
        heading.add(Theme.label("Lịch sử chấm công của tôi",17,Font.BOLD,Theme.INK),BorderLayout.WEST);
        var controls=Theme.panel(new FlowLayout(FlowLayout.RIGHT,8,0));
        month.button().setToolTipText("Chọn tháng chấm công");
        controls.add(month.button());controls.add(fetch);heading.add(controls,BorderLayout.EAST);
        history.add(heading,BorderLayout.NORTH);
        Theme.table(records);history.add(Theme.scroll(records),BorderLayout.CENTER);add(history,BorderLayout.CENTER);
        fetch.addActionListener(e->reload());
    }

    void reload() {
        long request=++revision;
        owner.run(()->service.workAttendance(month.value().toString()),data->{
            if(request!=revision)return;
            boolean inside=data.path("checked_in").asBoolean();
            status.setText(inside?"Đang trong ca làm":"Chưa vào ca / đã ra ca");
            status.setForeground(inside?Theme.GREEN:Theme.INK);
            profile.setText(data.path("staff_name").asText()+"  ·  Mã chấm công "+data.path("access_code").asText());
            shift.setText(data.path("shift_starts_at").isNull()?"Ca làm: Chưa phân ca cố định":
                    "Ca làm: "+data.path("shift_starts_at").asText()+" – "+data.path("shift_ends_at").asText());
            clock.setText(inside?"Chấm công ra":"Chấm công vào");clock.setEnabled(true);
            var model=new DefaultTableModel(new String[]{"Giờ vào","Giờ ra"},0){
                @Override public boolean isCellEditable(int r,int c){return false;}
            };
            for(var row:data.path("records"))model.addRow(new Object[]{Vietnamese.format("checked_in_at",row.path("checked_in_at")),
                    row.path("checked_out_at").isNull()?"Đang trong ca":Vietnamese.format("checked_out_at",row.path("checked_out_at"))});
            records.setModel(model);
        },fetch,month.button(),clock);
    }
}
