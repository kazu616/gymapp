package vn.gymapp.client.view.equipment;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import vn.gymapp.client.service.report.ReportService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.LocalTableFilter;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.view.common.Vietnamese;

public final class EquipmentSummaryView extends JPanel {
    private JsonNode equipmentRows;

    public EquipmentSummaryView(Window window, ReportService reportService) {
        super(new BorderLayout());
        setOpaque(false);
        JPanel panel = Theme.card(new BorderLayout(10,10));
        JPanel controls = Theme.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton fetch = Theme.button("Tải số lượng",true);
        JTable table = new JTable();
        Theme.table(table);
        controls.add(fetch);
        controls.add(new LocalTableFilter(window,table,"equipment",List.of("name","model_name","status","quantity","total_vnd"),() -> equipmentRows).controls());
        panel.add(controls,BorderLayout.NORTH);
        panel.add(Theme.scroll(table),BorderLayout.CENTER);
        fetch.addActionListener(e->window.run(reportService::equipment,items->{
            JsonNode rows = Vietnamese.node(items);
            equipmentRows = rows;
            DefaultTableModel model = readOnly("Thiết bị","Mẫu thiết bị","Trạng thái","Số lượng","Tổng giá trị");
            for(JsonNode row:rows) model.addRow(List.of("name","model_name","status","quantity","total_vnd")
                    .stream().map(key->Vietnamese.format(key,row.path(key))).toArray());
            table.setModel(model);
        },fetch));
        add(panel, BorderLayout.CENTER);
    }

    private DefaultTableModel readOnly(String... columns) {
        return new DefaultTableModel(columns,0) {
            @Override public boolean isCellEditable(int row,int column) { return false; }
        };
    }

}
