package vn.gymapp.client.view.equipment;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class EquipmentView extends BaseTableView {
    public EquipmentView(Window window, CatalogService catalogService, String title) {
        super(window, catalogService, "equipment", title, List.of("asset_code", "name", "model_name", "status",
                "unit_price_vnd", "purchased_on", "note"));
        addCreateButton();
        addEditButton();
        addRemoveButton("Xóa");
    }
}
