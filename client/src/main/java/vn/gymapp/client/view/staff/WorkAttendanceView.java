package vn.gymapp.client.view.staff;

import java.awt.*;
import java.time.YearMonth;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import vn.gymapp.client.model.dto.response.attendance.ShiftResponse;
import vn.gymapp.client.model.enums.ScanAction;
import vn.gymapp.client.service.attendance.AttendanceService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.MonthPicker;
import vn.gymapp.client.view.common.ScreenLifecycle;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.view.common.Vietnamese;

public final class WorkAttendanceView extends JPanel implements ScreenLifecycle {
    @Override
    public void onOpen() {
        reload();
    }

    private final Window owner;
    private final AttendanceService attendanceService;
    private final MonthPicker month=new MonthPicker(YearMonth.now());
    private final JLabel status=Theme.label("Đang tải chấm công…",21,Font.BOLD,Theme.INK);
    private final JLabel profile=Theme.label(" ",14,Font.PLAIN,Theme.MUTED);
    private final JLabel shift=Theme.label(" ",14,Font.PLAIN,Theme.MUTED);
    private final JButton clock=Theme.button("Chấm công",true);
    private final JButton fetch=Theme.button("Xem lịch sử",false);
    private final JTable records=new JTable();
    private long revision;

    public WorkAttendanceView(Window owner, AttendanceService attendanceService) {
        super(new BorderLayout(0,16));setOpaque(false);this.owner=owner;this.attendanceService = attendanceService;
        JPanel current = Theme.card(new BorderLayout(16,0));
        JPanel summary = Theme.panel(new GridLayout(0,1,0,8));
        summary.add(status);summary.add(profile);summary.add(shift);
        current.add(summary,BorderLayout.CENTER);
        JPanel action = Theme.panel(new FlowLayout(FlowLayout.RIGHT,0,0));action.add(clock);
        current.add(action,BorderLayout.EAST);add(current,BorderLayout.NORTH);
        clock.setEnabled(false);
        clock.addActionListener(e->owner.run(attendanceService::clock,result->{
            if(result.action() == ScanAction.IGNORED)owner.message("Vừa ghi nhận chấm công, vui lòng chờ trước khi chấm lại.");
            reload();
        },clock));
        JPanel history = Theme.card(new BorderLayout(0,14));
        JPanel heading = Theme.panel(new BorderLayout(10,0));
        heading.add(Theme.label("Lịch sử chấm công của tôi",17,Font.BOLD,Theme.INK),BorderLayout.WEST);
        JPanel controls = Theme.panel(new FlowLayout(FlowLayout.RIGHT,8,0));
        month.button().setToolTipText("Chọn tháng chấm công");
        controls.add(month.button());controls.add(fetch);heading.add(controls,BorderLayout.EAST);
        history.add(heading,BorderLayout.NORTH);
        Theme.table(records);history.add(Theme.scroll(records),BorderLayout.CENTER);add(history,BorderLayout.CENTER);
        fetch.addActionListener(e->reload());
    }

    void reload() {
        long request=++revision;
        owner.run(()->attendanceService.workAttendance(month.value().toString()),data->{
            if(request!=revision)return;
            boolean inside=data.checkedIn();
            status.setText(inside?"Đang trong ca làm":"Chưa vào ca / đã ra ca");
            status.setForeground(inside?Theme.GREEN:Theme.INK);
            profile.setText(data.staffName()+"  ·  Mã chấm công "+data.accessCode());
            shift.setText(data.shiftStartsAt()==null?"Ca làm: Chưa phân ca cố định":
                    "Ca làm: "+data.shiftStartsAt()+" – "+data.shiftEndsAt());
            clock.setText(inside?"Chấm công ra":"Chấm công vào");clock.setEnabled(true);
            DefaultTableModel model = new DefaultTableModel(new String[]{"Giờ vào","Giờ ra"},0){
                @Override public boolean isCellEditable(int r,int c){return false;}
            };
            for(ShiftResponse row:data.records())model.addRow(new Object[]{Vietnamese.format("checked_in_at",Vietnamese.node(row.checkedInAt())),
                    row.checkedOutAt()==null?"Đang trong ca":Vietnamese.format("checked_out_at",Vietnamese.node(row.checkedOutAt()))});
            records.setModel(model);
        },fetch,month.button(),clock);
    }
}
