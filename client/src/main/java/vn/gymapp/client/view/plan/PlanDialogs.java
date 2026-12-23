package vn.gymapp.client.view.plan;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.view.common.Vietnamese;

public final class PlanDialogs {
    private PlanDialogs() {}

    public static void show(Window owner,JsonNode plan) {
        JDialog dialog = new JDialog(owner,"Thông tin gói tập",true);
        JPanel card = Theme.card(new BorderLayout(0,16));
        JPanel summary = Theme.panel(new GridLayout(0,1,0,8));
        summary.add(Theme.label(plan.path("name").asText(),22,Font.BOLD,Theme.INK));
        summary.add(Theme.label("Mã gói: "+plan.path("code").asText()+"  ·  Thời hạn: "+plan.path("duration_value").asText()+
                (plan.path("duration_unit").asText().equals("MONTH")?" tháng":" ngày"),14,Font.PLAIN,Theme.INK));
        summary.add(Theme.label("Khung giờ: "+Vietnamese.option("access_windows",plan.path("access_windows").asText()),14,Font.PLAIN,Theme.INK));
        summary.add(Theme.label("Giá niêm yết: "+Vietnamese.format("list_price_vnd",plan.path("list_price_vnd")),14,Font.BOLD,Theme.INK));
        card.add(summary,BorderLayout.NORTH);
        card.add(services(plan.path("services")),BorderLayout.CENTER);
        JPanel footer = Theme.panel(new FlowLayout(FlowLayout.RIGHT));
        JButton close = Theme.button("Đóng",false);close.addActionListener(e->dialog.dispose());footer.add(close);
        card.add(footer,BorderLayout.SOUTH);dialog.setContentPane(card);
        dialog.setSize(Math.min(760,owner.getWidth()-40),Math.min(520,owner.getHeight()-40));
        dialog.setLocationRelativeTo(owner);dialog.setVisible(true);
    }

    public static JPanel services(JsonNode rows) {
        JPanel section = Theme.panel(new BorderLayout(0,10));
        section.add(Theme.label("Dịch vụ trong gói",17,Font.BOLD,Theme.INK),BorderLayout.NORTH);
        DefaultTableModel model = new DefaultTableModel(new String[]{"Mã dịch vụ","Tên dịch vụ","Mô tả"},0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        for(JsonNode service:rows)model.addRow(new Object[]{service.path("code").asText(),service.path("name").asText(),
                Vietnamese.format("description",service.path("description"))});
        JTable table = new JTable(model);Theme.table(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(300);
        section.add(Theme.scroll(table),BorderLayout.CENTER);return section;
    }
}
