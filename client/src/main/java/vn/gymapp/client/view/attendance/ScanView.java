package vn.gymapp.client.view.attendance;

import java.awt.*;
import java.util.*;
import javax.swing.*;
import vn.gymapp.client.model.enums.ScanAction;
import vn.gymapp.client.service.attendance.AttendanceService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.Theme;

public final class ScanView extends JPanel {
    public ScanView(Window window, AttendanceService attendanceService) {
        super(new BorderLayout());
        setOpaque(false);
        JPanel card = Theme.card(new BorderLayout(0,14));
        JTextField input = Theme.input(new JTextField(22));
        vn.gymapp.client.view.common.TextLimits.attach(input, "access_code");
        input.getAccessibleContext().setAccessibleName("Mã ra vào");
        JButton scan = Theme.button("Ghi lượt",true);
        JLabel result = Theme.label("Quét NFC, QR hoặc nhập mã rồi nhấn Enter.",14,Font.PLAIN,Theme.MUTED);
        JPanel controls = Theme.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.add(input);
        controls.add(scan);
        card.add(Theme.label(Theme.required("Mã hội viên / khách tập ngày / nhân viên"),17,Font.BOLD,Theme.INK),BorderLayout.NORTH);
        card.add(controls,BorderLayout.CENTER);
        card.add(result,BorderLayout.SOUTH);
        add(card,BorderLayout.NORTH);
        Runnable submit=()->{
            if(!scan.isEnabled()) return;
            String code=input.getText().strip();
            if(code.isBlank()) return;
            input.selectAll();
            window.run(()->attendanceService.scan(code),response->{
                ScanAction action = response.action();
                String message=switch(action) {
                    case CHECK_IN -> "Đã ghi giờ vào";
                    case CHECK_OUT -> "Đã ghi giờ ra";
                    default -> "Đã bỏ qua lần đọc trùng";
                };
                result.setText(message+"  ·  Mã ra vào "+code);
                result.setForeground(action == ScanAction.IGNORED?Theme.AMBER:Theme.GREEN);
                input.setText("");
                input.requestFocusInWindow();
                window.updated();
            },scan);
        };
        input.addActionListener(e->submit.run());
        scan.addActionListener(e->submit.run());
    }
}
