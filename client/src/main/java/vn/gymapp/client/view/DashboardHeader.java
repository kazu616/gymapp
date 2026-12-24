package vn.gymapp.client.view;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import vn.gymapp.client.config.ClientServices;
import vn.gymapp.client.model.SessionUser;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.view.common.Vietnamese;

final class DashboardHeader extends JPanel {
    private final Window window;
    private final ClientServices services;
    private final SessionUser user;

    DashboardHeader(Window window, ClientServices services, SessionUser user) {
        super(new BorderLayout(12, 0));
        this.window = window;
        this.services = services;
        this.user = user;
        setBackground(Theme.WHITE);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.LINE),
                BorderFactory.createEmptyBorder(12,24,12,24)));
        JPanel scope = Theme.panel(new BorderLayout(0, 7));
        scope.add(Theme.label(workspaceName(), 15, Font.BOLD, Theme.INK), BorderLayout.NORTH);
        if (user.tenantAdmin()) scope.add(branchSelector(), BorderLayout.SOUTH);
        add(scope, BorderLayout.WEST);
        JPanel account = Theme.panel(new FlowLayout(FlowLayout.RIGHT,12,0));
        account.add(Theme.label(user.name()+"  ·  "+Vietnamese.option("role",user.role().name()),13,Font.PLAIN,Theme.MUTED));
        JButton logout = Theme.button("Đăng xuất",false);
        logout.addActionListener(e->window.run(()->{
            try { services.auth().logout(); } catch(Exception ignored) {}
            return null;
        },ignored -> window.showLogin(),logout));
        account.add(logout);
        add(account,BorderLayout.EAST);
    }

    private String workspaceName() {
        if (user.platform()) return "Quản trị nền tảng";
        if (user.tenantAdmin()) return "Quản trị đại lý";
        if (user.coach()) return "Không gian huấn luyện viên";
        if (user.attendant()) return "Quầy phòng tập";
        return "Quản lý phòng tập";
    }

    private JComboBox<BranchOption> branchSelector() {
        JComboBox<BranchOption> branches = Theme.input(new JComboBox<>());
        branches.setPreferredSize(new Dimension(270, 36));
        window.run(services.catalog()::availableBranches, rows -> {
            branches.addItem(new BranchOption("", "Toàn chuỗi"));
            for (JsonNode row : rows) {
                BranchOption branch = new BranchOption(row.path("id").asText(), row.path("name").asText());
                branches.addItem(branch);
                if (branch.id().equals(user.branchId())) branches.setSelectedItem(branch);
            }
            branches.addActionListener(event -> selectBranch(branches));
        }, branches);
        return branches;
    }

    private void selectBranch(JComboBox<BranchOption> branches) {
        BranchOption choice = (BranchOption) branches.getSelectedItem();
        if (choice == null || choice.id().equals(user.branchId())) return;
        window.run(() -> services.auth().selectBranch(choice.id()), window::showDashboard, branches);
    }

    private record BranchOption(String id,String name) {
        @Override public String toString(){return name;}
    }

}
