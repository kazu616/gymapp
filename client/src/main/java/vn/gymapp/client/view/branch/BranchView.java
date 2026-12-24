package vn.gymapp.client.view.branch;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.model.SessionUser;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class BranchView extends BaseTableView {
    private static List<String> inputFields(SessionUser user) {
        if (user.platform()) {
            return List.of("tenant_id", "code", "name", "address",
                "opened_on", "opens_at", "closes_at", "bank_name",
                "bank_account_no", "bank_account_holder", "payment_methods", "is_active");
        }
        return List.of("code", "name", "address", "opened_on",
                "opens_at", "closes_at", "bank_name", "bank_account_no",
                "bank_account_holder", "payment_methods", "is_active");
    }

    public BranchView(Window window, CatalogService catalogService, String title) {
        super(window, catalogService, "branch", title, inputFields(window.user()));
        addCreateButton();
        addEditButton();
        addRemoveButton("Ngừng / xóa");
    }

    @Override
    protected void configureColumns(List<String> columns) {
        if (columns.remove("tenant_name")) columns.add(2, "tenant_name");
    }
}
