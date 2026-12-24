package vn.gymapp.client.view.staff;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class StaffView extends BaseTableView {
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
    protected void prepareSubmission(Map<String, Object> form, boolean editing) {
        if (editing && form.get("password") == null) form.remove("password");
    }
}
