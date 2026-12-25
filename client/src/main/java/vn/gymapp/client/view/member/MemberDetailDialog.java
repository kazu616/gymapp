package vn.gymapp.client.view.member;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.AccessCodeDialog;
import vn.gymapp.client.view.common.LocalTableFilter;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.view.common.Vietnamese;
import vn.gymapp.client.view.plan.PlanDialogs;

final class MemberDetailDialog {
    private final Window window;

    MemberDetailDialog(Window window) {
        this.window = window;
    }

    void open(JsonNode member) {
        JDialog dialog = new JDialog(window,"Chi tiết hội viên",true);
        JPanel content = Theme.card(new BorderLayout(0,16));
        JPanel heading = Theme.panel(new BorderLayout(12,0));
        heading.add(Theme.label(member.path("full_name").asText(),24,Font.BOLD,Theme.INK),BorderLayout.CENTER);
        JButton access = Theme.button("Xem mã vào phòng",false);
        access.addActionListener(e->AccessCodeDialog.show(window,"Mã hội viên",member.path("access_code").asText(),member.path("full_name").asText()));
        if(!window.user().coach())heading.add(access,BorderLayout.EAST);content.add(heading,BorderLayout.NORTH);
        DetailSections sections = new DetailSections();
        JPanel profile = Theme.panel(new GridLayout(0,2,16,9));
        for(String field:List.of("access_code","phone_e164","cccd","date_of_birth","gender","email","address","coach_staff_id","note",
                "is_active","plan_name","plan_starts_at","plan_ends_at","membership_status")) {
            if (field.equals("access_code") && !member.hasNonNull(field)) continue;
            if (field.equals("cccd") && window.user().coach()) continue;
            profile.add(Theme.label(field.equals("coach_staff_id")?"PT phụ trách":Vietnamese.label("member",field),13,Font.PLAIN,Theme.MUTED));
            String text=Vietnamese.format(field,member.path(field));
            if(field.equals("coach_staff_id")) {
                if(member.path(field).isNull() || member.path(field).isMissingNode()) text="Chưa phân công";
                else text=member.path("coach_staff_name").asText("PT")+" - NV"+member.path(field).asText();
            }
            JLabel value = Theme.label(text,14,Font.BOLD,Theme.INK);
            value.setToolTipText(value.getText());
            profile.add(value);
        }
        sections.add(profile,BorderLayout.NORTH);
        JTable table = new JTable();
        Theme.table(table);
        List<String> fields = List.of("plan_name","starts_at","ends_at","paid_at","paid_amount_vnd","credit_amount_vnd","superseded_at","payment_method");
        DefaultTableModel model = new DefaultTableModel(fields.stream().map(Vietnamese::label).toArray(),0) {
            @Override public boolean isCellEditable(int row,int column) { return false; }
        };
        for(JsonNode item:member.path("membership_history"))
            model.addRow(fields.stream().map(field->Vietnamese.format(field,item.path(field))).toArray());
        table.setModel(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for(int i=0;i<fields.size();i++) table.getColumnModel().getColumn(i).setPreferredWidth(i==0?200:170);
        JPanel purchases = Theme.panel(new BorderLayout(0,10));
        JPanel historyHeader = Theme.panel(new BorderLayout(0,8));
        historyHeader.add(Theme.label("Lịch sử mua và gia hạn",17,Font.BOLD,Theme.INK),BorderLayout.NORTH);
        historyHeader.add(new LocalTableFilter(window,table,"membership",fields,()->member.path("membership_history")).controls(),BorderLayout.SOUTH);
        purchases.add(historyHeader,BorderLayout.NORTH);
        JScrollPane scroll = Theme.scroll(table);
        scroll.setPreferredSize(new Dimension(660,180));
        purchases.add(scroll,BorderLayout.CENTER);
        sections.add(window.user().coach()?PlanDialogs.services(member.path("plan_services")):purchases,BorderLayout.CENTER);
        JScrollPane body = Theme.scroll(sections);
        body.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        content.add(body,BorderLayout.CENTER);
        JButton close = Theme.button("Đóng",false);
        close.addActionListener(e->dialog.dispose());
        JPanel footer = Theme.panel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(close);
        content.add(footer,BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setSize(Math.min(840,window.getWidth()-40),Math.min(760,window.getHeight()-40));
        dialog.setLocationRelativeTo(window);
        SwingUtilities.invokeLater(()->{
            close.requestFocusInWindow();
            body.getViewport().setViewPosition(new Point(0,0));
            scroll.getViewport().setViewPosition(new Point(0,0));
        });
        dialog.setVisible(true);
    }

    private static final class DetailSections extends JPanel implements Scrollable {
        DetailSections() {
            super(new BorderLayout(0,16));
            setOpaque(false);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visible,int orientation,int direction) { return 24; }
        @Override public int getScrollableBlockIncrement(Rectangle visible,int orientation,int direction) {
            return Math.max(24,visible.height-24);
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
