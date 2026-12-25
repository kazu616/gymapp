package vn.gymapp.client.view.member;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.model.dto.request.payment.MembershipRequest;
import vn.gymapp.client.model.dto.request.payment.UpgradeRequest;
import vn.gymapp.client.service.membership.MemberService;
import vn.gymapp.client.service.payment.PaymentService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.view.common.Vietnamese;
import vn.gymapp.client.view.payment.PaymentCheckout;

final class MemberPurchaseDialog {
    private final Window window;
    private final MemberService memberService;
    private final PaymentService paymentService;
    private final Runnable saved;

    MemberPurchaseDialog(Window window, MemberService memberService, PaymentService paymentService,Runnable saved) {
        this.window=window;
        this.memberService = memberService;
        this.paymentService = paymentService;
        this.saved=saved;
    }

    void open(JsonNode member,String action) {
        boolean renewal=action.equals("renew");
        boolean upgrade=action.equals("upgrade");
        String permission=renewal?"can_renew":upgrade?"can_upgrade":"can_buy";
        if(!member.path("is_active").asBoolean() || !member.path(permission).asBoolean()) {
            window.message("Hội viên hoặc kỳ tập hiện tại chưa đủ điều kiện thực hiện thao tác này.");
            return;
        }
        window.run(()->new PurchaseData(memberService.availablePlans(),memberService.branch(window.user().branchId())),data->{
            BigDecimal credit = member.path("package_value_vnd").decimalValue();
            List<JsonNode> eligible = data.plans().stream().filter(plan->{
                if(renewal) return plan.path("id").asLong()==member.path("plan_id").asLong();
                if(upgrade) return plan.path("id").asLong()!=member.path("plan_id").asLong()
                        && plan.path("list_price_vnd").decimalValue().compareTo(credit)>0
                        && plan.path("list_price_vnd").decimalValue().compareTo(member.path("current_plan_price_vnd").decimalValue())>0;
                return true;
            }).toList();
            if(eligible.isEmpty()) {window.message("Không có gói đang mở bán phù hợp.");return;}
            JDialog dialog = new JDialog(window,renewal?"Gia hạn gói tập":upgrade?"Chuyển lên gói cao hơn":"Mua gói tập",true);
            JPanel form = Theme.card(new BorderLayout(0,18));
            form.add(Theme.label(member.path("full_name").asText(),20,Font.BOLD,Theme.INK),BorderLayout.NORTH);
            JPanel fields = Theme.panel(new GridLayout(0,1,0,9));
            JComboBox<PlanOption> planBox = new JComboBox<PlanOption>();
            for(JsonNode plan:eligible) planBox.addItem(new PlanOption(plan));
            fields.add(new JLabel(Theme.required("Gói tập")));
            fields.add(Theme.input(planBox));
            if(upgrade) {
                fields.add(Theme.label("Khấu trừ "+Vietnamese.number(credit,0)+" ₫ từ gói hiện tại",14,Font.PLAIN,Theme.MUTED));
                JLabel payable = Theme.label("",17,Font.BOLD,Theme.BRAND);
                Runnable update=()->{
                    PlanOption selected = (PlanOption)planBox.getSelectedItem();
                    payable.setText("Cần thanh toán "+Vietnamese.number(
                            selected.plan().path("list_price_vnd").decimalValue().subtract(credit),0)+" ₫");
                };
                planBox.addActionListener(e->update.run());
                update.run();
                fields.add(payable);
                fields.add(Theme.label("Gói mới tính thời hạn từ lúc chuyển.",13,Font.PLAIN,Theme.MUTED));
            }
            if(renewal) fields.add(Theme.label("Hết hạn "+Vietnamese.format("plan_ends_at",member.path("plan_ends_at")),
                    13,Font.PLAIN,Theme.MUTED));
            JComboBox<String> payment = new JComboBox<String>(java.util.Arrays.stream(data.branch().path("payment_methods").asText().split(","))
                    .filter(method->List.of("CASH","TRANSFER").contains(method)).toArray(String[]::new));
            fields.add(new JLabel(Theme.required("Thanh toán bằng")));
            payment.setRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus) {
                    return super.getListCellRendererComponent(list,value==null?"Chọn phương thức":
                            Vietnamese.option("payment_method",value.toString()),index,selected,focus);
                }
            });
            fields.add(Theme.input(payment));
            form.add(fields,BorderLayout.CENTER);
            JPanel footer = Theme.panel(new FlowLayout(FlowLayout.RIGHT));
            JButton cancel = Theme.button("Đóng",false);
            cancel.addActionListener(e->dialog.dispose());
            JButton submit = Theme.button(renewal?"Xác nhận gia hạn":upgrade?"Xác nhận chuyển gói":"Xác nhận mua",true);
            String requestKey=java.util.UUID.randomUUID().toString();
            footer.add(cancel);
            footer.add(submit);
            form.add(footer,BorderLayout.SOUTH);
            submit.addActionListener(e->{
                if(payment.getSelectedItem()==null) {window.message("Chọn phương thức thanh toán.");return;}
                PlanOption selected = (PlanOption)planBox.getSelectedItem();
                long memberId = member.path("id").asLong();
                long planId = selected.plan().path("id").asLong();
                long previousId = member.path("current_membership_id").asLong();
                String method = payment.getSelectedItem().toString();
                window.run(() -> upgrade
                        ? memberService.upgrade(new UpgradeRequest(memberId, planId, method, requestKey, previousId))
                        : memberService.membership(new MembershipRequest(memberId, planId, method, requestKey, renewal ? previousId : null)), result->{
                    dialog.dispose();
                    new PaymentCheckout(window, paymentService, result,saved).open();
                },submit);
            });
            dialog.setContentPane(form);
            dialog.getRootPane().setDefaultButton(submit);
            dialog.pack();
            dialog.setLocationRelativeTo(window);
            dialog.setVisible(true);
        });
    }

    private record PurchaseData(List<JsonNode> plans,JsonNode branch) {}
    private record PlanOption(JsonNode plan) {
        @Override public String toString() {
            return plan.path("name").asText()+" · "+Vietnamese.format("list_price_vnd",plan.path("list_price_vnd"))
                    +" · "+Vietnamese.option("access_windows",plan.path("access_windows").asText());
        }
    }
}
