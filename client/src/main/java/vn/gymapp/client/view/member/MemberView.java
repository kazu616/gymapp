package vn.gymapp.client.view.member;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.service.membership.MemberService;
import vn.gymapp.client.service.payment.PaymentService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class MemberView extends BaseTableView {
    private final MemberService memberService;
    private final PaymentService paymentService;

    public MemberView(Window window, CatalogService catalogService, String title, MemberService memberService, PaymentService paymentService) {
        super(window, catalogService, "member", title, List.of("full_name", "date_of_birth", "gender", "phone_e164", "cccd",
                "email", "address", "coach_staff_id", "note",
                "is_active"));
        this.memberService = memberService;
        this.paymentService = paymentService;
        boolean editable = window.user().manager() || window.user().attendant();
        if (editable) addCreateButton();
        installContextMenu(editable);
    }

    private void installContextMenu(boolean editable) {
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent event) {
                showMenu(event, editable);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent event) {
                showMenu(event, editable);
            }
        });
    }

    private void showMenu(java.awt.event.MouseEvent event, boolean editable) {
        if (!event.isPopupTrigger() || displayedRows == null) return;
        int index = table.rowAtPoint(event.getPoint());
        if (index < 0) return;

        table.setRowSelectionInterval(index, index);
        JsonNode member = displayedRows.get(table.convertRowIndexToModel(index));
        JPopupMenu menu = new JPopupMenu();
        item(menu, "Chi tiết", true, this::showDetails);
        if (editable) {
            menu.addSeparator();
            boolean canBuy = member.path("can_buy").asBoolean();
            boolean canRenew = member.path("can_renew").asBoolean();
            boolean canUpgrade = member.path("can_upgrade").asBoolean();
            if (canBuy) item(menu, "Mua gói", true, () -> purchase("buy"));
            if (!canBuy || canRenew) {
                item(menu, "Gia hạn", canRenew, () -> purchase("renew"));
                item(menu, "Chuyển lên gói cao hơn", canUpgrade, () -> purchase("upgrade"));
            }
            menu.addSeparator();
            item(menu, "Sửa thông tin", true, () -> edit(true));
            item(menu, "Ngừng hội viên", true, this::remove);
        }
        menu.show(table, event.getX(), event.getY());
    }

    @Override
    protected void configureColumns(List<String> columns) {
        columns.clear();
        if (!window.user().coach()) columns.add("access_code");
        columns.addAll(List.of("full_name", "phone_e164", "plan_name", "plan_ends_at", "membership_status", "is_active"));
    }

    private void showDetails() {
        String memberId = selected();
        if (memberId == null) return;
        MemberDetailDialog dialog = new MemberDetailDialog(window);
        window.run(() -> memberService.member(memberId), dialog::open);
    }

    private void purchase(String action) {
        String memberId = selected();
        if (memberId == null) return;
        MemberPurchaseDialog dialog = new MemberPurchaseDialog(window, memberService, paymentService, this::refreshAfterSale);
        window.run(() -> memberService.member(memberId), member -> dialog.open(member, action));
    }

    private void refreshAfterSale() {
        window.updated();
        reload();
    }
}
