package vn.gymapp.client.view.staff;

import java.util.List;
import java.util.Map;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class StaffView extends BaseTableView {
    private static final List<String> PRIORITY_COLUMNS = List.of(
            "access_code", "full_name", "role", "monthly_salary_vnd", "managed_members");

    public StaffView(Window window, CatalogService catalogService, String title) {
        super(window, catalogService, "staff", title, List.of("full_name", "date_of_birth", "gender", "phone",
                "email", "address", "role", "monthly_salary_vnd",
                "hired_on", "shift_starts_at", "shift_ends_at", "username",
                "password", "is_active"));
        addCreateButton();
        addEditButton();
        addRemoveButton("Ngừng / xóa");
    }

    @Override
    protected void configureColumns(List<String> columns) {
        columns.remove("id");
        columns.removeAll(PRIORITY_COLUMNS);
        columns.addAll(0, PRIORITY_COLUMNS);
    }

    @Override
    protected void prepareSubmission(Map<String, Object> form, boolean editing) {
        if (editing && form.get("password") == null) form.remove("password");
    }
}
