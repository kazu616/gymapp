package vn.gymapp.client.view.plan;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class PlanView extends BaseTableView {
    public PlanView(Window window, CatalogService catalogService, String title) {
        super(window, catalogService, "plan", title, List.of("code", "name", "kind", "duration_value",
                "duration_unit", "access_windows", "list_price_vnd", "service_ids",
                "description", "is_active"));
        if (!window.user().coach()) {
            addCreateButton();
            addEditButton();
            addRemoveButton("Ngừng / xóa");
        }
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if(e.getClickCount()==2 && SwingUtilities.isLeftMouseButton(e))planDetail();
            }
            @Override public void mousePressed(java.awt.event.MouseEvent e){popup(e);}
            @Override public void mouseReleased(java.awt.event.MouseEvent e){popup(e);}
            private void popup(java.awt.event.MouseEvent e) {
                if(!e.isPopupTrigger())return;
                int row=table.rowAtPoint(e.getPoint());if(row<0)return;
                table.setRowSelectionInterval(row,row);
                JPopupMenu menu = new JPopupMenu();item(menu,"Xem dịch vụ trong gói",true,()->planDetail());
                menu.show(table,e.getX(),e.getY());
            }
        });
    }

    @Override
    protected void configureColumns(List<String> columns) {
        if (!window.user().coach()) return;
        columns.clear();
        columns.addAll(List.of("code", "name", "duration_value", "duration_unit", "access_windows", "list_price_vnd", "is_active"));
    }

    private void planDetail() {
        String id=selected();if(id==null)return;
        window.run(()->catalogService.get("plan",id),plan->PlanDialogs.show(window,plan));
    }
}
