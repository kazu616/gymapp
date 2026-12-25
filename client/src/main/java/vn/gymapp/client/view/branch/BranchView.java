package vn.gymapp.client.view.branch;

import java.util.Map;
import java.util.List;
import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import vn.gymapp.client.service.platform.PlatformService;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class BranchView extends BaseTableView {
    private final String tenantId;

    private static List<String> inputFields() {
        return List.of("code", "name", "address", "opened_on",
                "opens_at", "closes_at", "bank_name", "bank_account_no",
                "bank_account_holder", "payment_methods", "is_active");
    }

    public BranchView(Window window, CatalogService catalogService, String title) {
        this(window, catalogService, title, null);
    }

    public BranchView(Window window, CatalogService catalogService, String title, String tenantId) {
        super(window, catalogService, "branch", title, inputFields());
        this.tenantId = tenantId;
        if (tenantId != null) restrictTo("tenant_id", tenantId);
        addCreateButton();
        addEditButton();
        addRemoveButton("Ngừng / xóa");
    }

    public void enableManagerAccounts(PlatformService accounts) {
        BranchManagerDialog managers = new BranchManagerDialog(window, catalogService, accounts);
        JPanel actions = Theme.panel(new BorderLayout());
        JButton create = Theme.button(BranchManagerDialog.TITLE, true);
        create.addActionListener(event -> {
            int selected = table.getSelectedRow();
            if (selected < 0) managers.chooseBranch(window.user().tenantId());
            else managers.open(displayedRows.get(table.convertRowIndexToModel(selected)));
        });
        actions.add(create, BorderLayout.EAST);
        add(actions, BorderLayout.NORTH);
        rowActions(branch -> {}, (branch, menu) -> {
            item(menu, BranchManagerDialog.TITLE, branch.path("is_active").asBoolean(), () -> managers.open(branch));
            addEditActions(menu);
        });
    }

    @Override
    protected void prepareSubmission(Map<String,Object> form, boolean editing) {
        if (!editing && tenantId != null) form.put("tenant_id", tenantId);
    }

    @Override
    protected void configureColumns(List<String> columns) {
        if (columns.remove("tenant_name")) columns.add(2, "tenant_name");
    }
}
