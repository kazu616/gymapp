package vn.gymapp.client.view.branch;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;
import vn.gymapp.client.view.common.Vietnamese;

public final class CostView extends BaseTableView {
    public CostView(Window window, CatalogService catalogService, String title) {
        super(window, catalogService, "cost", title, List.of("period_month", "electricity_kwh", "electricity_rate_vnd", "water_m3",
                "water_rate_vnd", "payroll_vnd", "other_operating_vnd", "note"));
        addCreateButton();
        addEditButton();
        addRemoveButton("Xóa");
    }

    @Override
    protected void openCreateForm(JButton create) {
        window.run(catalogService::costDefaults, defaults -> showForm(null, Vietnamese.node(defaults)), create);
    }

    @Override
    protected String keyField() {
        return "period_month";
    }

    @Override
    protected List<String> formFields(boolean editing) {
        List<String> fields = new ArrayList<>(super.formFields(editing));
        if (editing) fields.remove(keyField());
        return fields;
    }
}
