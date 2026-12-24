package vn.gymapp.client.view;

import java.awt.*;
import java.util.*;
import javax.swing.*;
import vn.gymapp.client.config.ClientServices;
import vn.gymapp.client.model.SessionUser;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.attendance.AttendanceHistoryView;
import vn.gymapp.client.view.attendance.ScanView;
import vn.gymapp.client.view.branch.BranchProfile;
import vn.gymapp.client.view.branch.BranchView;
import vn.gymapp.client.view.branch.CostView;
import vn.gymapp.client.view.daypass.DayPassHistoryView;
import vn.gymapp.client.view.daypass.DayPassView;
import vn.gymapp.client.view.equipment.EquipmentSummaryView;
import vn.gymapp.client.view.equipment.EquipmentView;
import vn.gymapp.client.view.equipment.RepairView;
import vn.gymapp.client.view.member.MemberView;
import vn.gymapp.client.view.payment.PaymentHistory;
import vn.gymapp.client.view.plan.PlanView;
import vn.gymapp.client.view.platform.LicenseHistoryView;
import vn.gymapp.client.view.platform.PlatformActionsView;
import vn.gymapp.client.view.platform.TenantView;
import vn.gymapp.client.view.report.ReportView;
import vn.gymapp.client.view.service.ServiceView;
import vn.gymapp.client.view.staff.StaffView;
import vn.gymapp.client.view.staff.WorkAttendanceView;

final class WorkspaceMenu {
    private final Window window;
    private final ClientServices services;
    private final Navigation navigation;

    WorkspaceMenu(Window window, ClientServices services, Navigation navigation) {
        this.window = window;
        this.services = services;
        this.navigation = navigation;
    }

    void build(SessionUser user) {
        if (user.manager() || user.platform()) {
            navigation.group("Tổng quan");
            navigation.add("Báo cáo", new ReportView(window, services.report(), user.platform()));
        }
        if (user.platform()) {
            addPlatformMenu();
        } else if (user.tenantAdmin()) {
            addTenantMenu(user);
        } else if (user.coach()) {
            addCoachMenu();
        } else {
            addBranchMenu(user);
        }
    }

    private void addPlatformMenu() {
        navigation.group("Nền tảng");
        navigation.add(new TenantView(window, services.catalog(), "Đại lý"));
        navigation.add(new BranchView(window, services.catalog(), "Chi nhánh"));
        navigation.add(new LicenseHistoryView(window, services.catalog(), "Lịch sử giấy phép"));
        navigation.add("Cấp / thu hồi giấy phép", new PlatformActionsView(window, services.platform()));
    }

    private void addTenantMenu(SessionUser user) {
        navigation.group("Đại lý của tôi");
        navigation.add(new TenantView(window, services.catalog(), "Thông tin đại lý"));
        navigation.add(new BranchView(window, services.catalog(), "Các chi nhánh"));
        navigation.add(new LicenseHistoryView(window, services.catalog(), "Giấy phép của chuỗi"));
        if (!user.branchId().isBlank()) addBranchMenu(user);
    }

    private void addCoachMenu() {
        navigation.group("Công việc của tôi");
        addWorkAttendance();
        addMembers("Học viên phụ trách");
        navigation.add(new PlanView(window, services.catalog(), "Gói tập và dịch vụ"));
    }

    private void addWorkAttendance() {
        navigation.add("Chấm công", new WorkAttendanceView(window, services.attendance()));
    }

    private void addMembers(String title) {
        navigation.add(new MemberView(window, services.catalog(), title, services.member(), services.payment()));
    }

    private void addBranchMenu(SessionUser user) {
        navigation.group(user.tenantAdmin() ? "Chi nhánh đang chọn" : "Vận hành");
        if (user.attendant()) addWorkAttendance();
        navigation.add("Quét mã ra vào", new ScanView(window, services.attendance()));
        if (user.manager() || user.attendant()) {
            navigation.add("Vé tập ngày", new DayPassView(window, services.dayPass(), services.payment()));
            navigation.add("Thanh toán", new PaymentHistory(window, services.payment()));
        }
        addMembers(user.attendant() ? "Hội viên / bán gói" : "Hội viên");
        if (user.manager()) addManagementMenu(user);
    }

    private void addManagementMenu(SessionUser user) {
        CatalogService catalog = services.catalog();
        navigation.add(new AttendanceHistoryView(window, catalog, "Lịch sử ra vào"));
        navigation.add(new DayPassHistoryView(window, catalog, "Lịch sử vé ngày"));
        navigation.group("Danh mục");
        navigation.add(new PlanView(window, catalog, "Gói tập"));
        navigation.add(new ServiceView(window, catalog, "Dịch vụ"));
        navigation.group("Quản lý chi nhánh");
        navigation.add(new StaffView(window, catalog, "Nhân viên"));
        navigation.add(new EquipmentView(window, catalog, "Thiết bị"));
        navigation.add(new RepairView(window, catalog, "Sửa chữa"));
        navigation.add(new CostView(window, catalog, "Điện nước và chi phí"));
        navigation.add("Chi nhánh", new BranchProfile(window, catalog));
        if (!user.tenantAdmin()) {
            navigation.add(new LicenseHistoryView(window, catalog, "Giấy phép chi nhánh"));
        }
        navigation.add("Số lượng thiết bị", new EquipmentSummaryView(window, services.report()));
    }
}
