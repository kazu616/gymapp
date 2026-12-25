package vn.gymapp.client.view.platform;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.swing.*;
import vn.gymapp.client.config.ClientServices;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.branch.BranchView;
import vn.gymapp.client.view.branch.BranchManagerDialog;
import vn.gymapp.client.view.common.ScreenLifecycle;
import vn.gymapp.client.view.common.Theme;

public final class PlatformWorkspace extends JPanel implements ScreenLifecycle {
    private record Page(String heading, String hint, JPanel content) {}
    private final Deque<Page> pages = new ArrayDeque<>();
    private final Window window;
    private final ClientServices services;
    private final PlatformActions actions;
    private final BranchManagerDialog managers;

    public PlatformWorkspace(Window window, ClientServices services) {
        super(new BorderLayout(0, 10));
        setOpaque(false);
        this.window = window;
        this.services = services;
        actions = new PlatformActions(window, services.platform());
        managers = new BranchManagerDialog(window, services.catalog(), services.platform());
        TenantView tenants = new TenantView(window, services.catalog(), "Đại lý");
        tenants.rowActions(this::branches, (tenant, menu) -> {
            tenants.item(menu, "Xem chi nhánh", true, () -> branches(tenant));
            tenants.item(menu, "Lịch sử giấy phép toàn đại lý", true, () -> history(tenant, true));
            tenants.item(menu, "Tạo tài khoản chủ đại lý", true, () -> actions.createOwner(tenant));
            tenants.item(menu, BranchManagerDialog.TITLE, true, () -> managers.chooseBranch(tenant.path("id").asText()));
            tenants.addEditActions(menu);
        });
        pages.push(new Page("Danh sách đại lý", "Bấm vào đại lý để xem chi nhánh. Chuột phải để xem lịch sử hoặc tạo tài khoản.", tenants));
    }

    private void branches(JsonNode tenant) {
        BranchView branches = new BranchView(window, services.catalog(), "Chi nhánh", tenant.path("id").asText());
        branches.rowActions(branch -> history(branch, false), (branch, menu) -> {
            branches.item(menu, "Cấp giấy phép", true, () -> actions.issue(branch, () -> history(branch, false)));
            branches.item(menu, "Lịch sử giấy phép", true, () -> history(branch, false));
            branches.item(menu, BranchManagerDialog.TITLE, branch.path("is_active").asBoolean(), () -> managers.open(branch));
            branches.addEditActions(menu);
        });
        push("Chi nhánh · " + tenant.path("legal_name").asText(),
                "Bấm vào chi nhánh để xem lịch sử. Chuột phải để cấp giấy phép hoặc tạo quản lý.", branches);
    }

    private void history(JsonNode source, boolean tenant) {
        LicenseHistoryView licenses = new LicenseHistoryView(window, services.catalog(), "Lịch sử giấy phép");
        licenses.restrictTo(tenant ? "tenant_id" : "branch_id", source.path("id").asText());
        licenses.rowActions(license -> actions.details(license, licenses), (license, menu) ->
                licenses.item(menu, "Thu hồi giấy phép", actions.active(license), () -> actions.revoke(license, licenses)));
        String scope = tenant ? "Đại lý " + source.path("legal_name").asText() : "Chi nhánh " + source.path("name").asText();
        push("Lịch sử giấy phép · " + scope, "Bấm vào giấy phép để xem chi tiết và thu hồi khi đang hoạt động.", licenses);
    }

    private void push(String heading, String hint, JPanel content) {
        pages.push(new Page(heading, hint, content));
        render();
    }

    private void render() {
        removeAll();
        Page page = pages.element();
        JPanel bar = Theme.panel(new BorderLayout(12, 0));
        JPanel labels = Theme.panel(new BorderLayout(0, 4));
        JLabel heading = Theme.label(page.heading(), 17, Font.BOLD, Theme.INK);
        heading.setToolTipText(page.heading());
        labels.add(heading, BorderLayout.NORTH);
        labels.add(Theme.label(page.hint(), 13, Font.PLAIN, Theme.MUTED), BorderLayout.CENTER);
        bar.add(labels, BorderLayout.CENTER);
        if (pages.size() > 1) {
            JButton back = Theme.button("Quay lại", false);
            back.addActionListener(event -> { pages.pop(); render(); });
            bar.add(back, BorderLayout.WEST);
        }
        add(bar, BorderLayout.NORTH);
        add(page.content(), BorderLayout.CENTER);
        revalidate();
        repaint();
        if (page.content() instanceof ScreenLifecycle screen) screen.onOpen();
    }

    @Override public void onOpen() {
        while (pages.size() > 1) pages.pop();
        render();
    }

    @Override public void invalidateData() {
        for (Page page : pages) {
            if (page.content() instanceof ScreenLifecycle screen) screen.invalidateData();
        }
    }
}
