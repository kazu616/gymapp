package vn.gymapp.client.view.branch;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import javax.swing.JOptionPane;
import vn.gymapp.client.model.dto.request.platform.CreateAccountRequest;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.service.platform.PlatformService;
import vn.gymapp.client.view.Window;

public final class BranchManagerDialog {
    public static final String TITLE = "Tạo tài khoản quản lý chi nhánh";
    private final Window window;
    private final CatalogService catalog;
    private final PlatformService accounts;

    public BranchManagerDialog(Window window, CatalogService catalog, PlatformService accounts) {
        this.window = window;
        this.catalog = catalog;
        this.accounts = accounts;
    }

    public void chooseBranch(String tenantId) {
        window.run(() -> catalog.branchesForTenant(tenantId), rows -> {
            List<BranchOption> options = rows.stream()
                    .filter(row -> row.path("is_active").asBoolean())
                    .map(BranchOption::new).toList();
            if (options.isEmpty()) {
                window.message("Đại lý chưa có chi nhánh hoạt động. Hãy thêm hoặc kích hoạt chi nhánh trước.");
                return;
            }
            Object selected = JOptionPane.showInputDialog(window, "Chọn chi nhánh cho tài khoản quản lý",
                    TITLE, JOptionPane.PLAIN_MESSAGE, null, options.toArray(), options.get(0));
            if (selected instanceof BranchOption option) open(option.branch());
        });
    }

    public void open(JsonNode branch) {
        if (!branch.path("is_active").asBoolean()) {
            window.message("Hãy kích hoạt chi nhánh trước khi tạo tài khoản quản lý.");
            return;
        }
        String branchId = branch.path("id").asText();
        window.forms().open(TITLE + " · " + new BranchOption(branch), "branch-manager",
                List.of("full_name", "username", "password"), null, fields ->
                        accounts.createManager(branchId, new CreateAccountRequest(
                                (String) fields.get("full_name"), (String) fields.get("username"),
                                (String) fields.get("password"))), window::updated);
    }

    private record BranchOption(JsonNode branch) {
        @Override public String toString() {
            return branch.path("code").asText() + " · " + branch.path("name").asText();
        }
    }
}
