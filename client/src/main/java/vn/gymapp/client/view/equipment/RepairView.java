package vn.gymapp.client.view.equipment;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class RepairView extends BaseTableView {
    public RepairView(Window window, CatalogService catalogService, String title) {
        super(window, catalogService, "repair", title, List.of("equipment_id", "started_at", "finished_at", "cost_vnd",
                "note"));
        addCreateButton();
        addEditButton();
    }
}
