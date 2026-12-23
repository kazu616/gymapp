package vn.gymapp.client.view;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import vn.gymapp.client.service.GymService;

final class MemberDialogs {
    private final Window window;
    private final GymService service;
    private final Runnable saved;

    MemberDialogs(Window window,GymService service,Runnable saved) {
        this.window=window;
        this.service=service;
        this.saved=saved;
    }

    void detail(JsonNode member) {
        var dialog=new JDialog(window,"Chi tiết hội viên",true);
        var content=Theme.card(new BorderLayout(0,16));
        var heading=Theme.panel(new BorderLayout(12,0));
        heading.add(Theme.label(member.path("full_name").asText(),24,Font.BOLD,Theme.INK),BorderLayout.CENTER);
        var access=Theme.button("Xem mã vào phòng",false);
        access.addActionListener(e->AccessCodeDialog.show(window,"Mã hội viên",member.path("id").asText(),member.path("full_name").asText()));
        if(!window.user().coach())heading.add(access,BorderLayout.EAST);content.add(heading,BorderLayout.NORTH);
        var sections=new DetailSections();
        var profile=Theme.panel(new GridLayout(0,2,16,9));
        for(String field:List.of("id","phone_e164","date_of_birth","gender","email","address","coach_staff_id","note",
                "is_active","plan_name","plan_starts_at","plan_ends_at","membership_status")) {
            profile.add(Theme.label(field.equals("coach_staff_id")?"PT phụ trách":Vietnamese.label("member",field),13,Font.PLAIN,Theme.MUTED));
            String text=Vietnamese.format(field,member.path(field));
            if(field.equals("coach_staff_id")) {
                if(member.path(field).isNull() || member.path(field).isMissingNode()) text="Chưa phân công";
                else text=member.path("coach_staff_name").asText("PT")+" - "+member.path(field).asText();
            }
            var value=Theme.label(text,14,Font.BOLD,Theme.INK);
            value.setToolTipText(value.getText());
            profile.add(value);
        }
        sections.add(profile,BorderLayout.NORTH);
        var table=new JTable();
        Theme.table(table);
        var fields=List.of("id","plan_name","starts_at","ends_at","paid_at","paid_amount_vnd","credit_amount_vnd","upgraded_from_id","superseded_at","payment_method");
        var model=new DefaultTableModel(fields.stream().map(Vietnamese::label).toArray(),0) {
            @Override public boolean isCellEditable(int row,int column) { return false; }
        };
        for(var item:member.path("membership_history"))
            model.addRow(fields.stream().map(field->Vietnamese.format(field,item.path(field))).toArray());
        table.setModel(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for(int i=0;i<fields.size();i++) table.getColumnModel().getColumn(i).setPreferredWidth(i==1?200:170);
        var purchases=Theme.panel(new BorderLayout(0,10));
        var historyHeader=Theme.panel(new BorderLayout(0,8));
        historyHeader.add(Theme.label("Lịch sử mua và gia hạn",17,Font.BOLD,Theme.INK),BorderLayout.NORTH);
        historyHeader.add(new LocalTableFilter(window,table,"membership",fields,()->member.path("membership_history")).controls(),BorderLayout.SOUTH);
        purchases.add(historyHeader,BorderLayout.NORTH);
        var scroll=Theme.scroll(table);
        scroll.setPreferredSize(new Dimension(660,180));
        purchases.add(scroll,BorderLayout.CENTER);
        sections.add(window.user().coach()?PlanDialogs.services(member.path("plan_services")):purchases,BorderLayout.CENTER);
        var body=Theme.scroll(sections);
        body.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        content.add(body,BorderLayout.CENTER);
        var close=Theme.button("Đóng",false);
        close.addActionListener(e->dialog.dispose());
        var footer=Theme.panel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(close);
        content.add(footer,BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setSize(Math.min(840,window.getWidth()-40),Math.min(760,window.getHeight()-40));
        dialog.setLocationRelativeTo(window);
        SwingUtilities.invokeLater(()->{
            close.requestFocusInWindow();
            body.getViewport().setViewPosition(new Point(0,0));
            scroll.getViewport().setViewPosition(new Point(0,0));
        });
        dialog.setVisible(true);
    }

    void purchase(JsonNode member,String action) {
        boolean renewal=action.equals("renew");
        boolean upgrade=action.equals("upgrade");
        String permission=renewal?"can_renew":upgrade?"can_upgrade":"can_buy";
        if(!member.path("is_active").asBoolean() || !member.path(permission).asBoolean()) {
            window.message("Hội viên hoặc kỳ tập hiện tại chưa đủ điều kiện thực hiện thao tác này.");
            return;
        }
        window.run(()->new PurchaseData(service.availablePlans(),service.get("branch",window.user().branchId())),data->{
            var credit=member.path("package_value_vnd").decimalValue();
            var eligible=data.plans().stream().filter(plan->{
                if(renewal) return plan.path("id").asLong()==member.path("plan_id").asLong();
                if(upgrade) return plan.path("id").asLong()!=member.path("plan_id").asLong()
                        && plan.path("list_price_vnd").decimalValue().compareTo(credit)>0
                        && plan.path("list_price_vnd").decimalValue().compareTo(member.path("current_plan_price_vnd").decimalValue())>0;
                return true;
            }).toList();
            if(eligible.isEmpty()) {window.message("Không có gói đang mở bán phù hợp.");return;}
            var dialog=new JDialog(window,renewal?"Gia hạn gói tập":upgrade?"Chuyển lên gói cao hơn":"Mua gói tập",true);
            var form=Theme.card(new BorderLayout(0,18));
            form.add(Theme.label(member.path("full_name").asText(),20,Font.BOLD,Theme.INK),BorderLayout.NORTH);
            var fields=Theme.panel(new GridLayout(0,1,0,9));
            var planBox=new JComboBox<PlanOption>();
            for(var plan:eligible) planBox.addItem(new PlanOption(plan));
            fields.add(new JLabel("Gói tập"));
            fields.add(Theme.input(planBox));
            if(upgrade) {
                fields.add(Theme.label("Khấu trừ "+Vietnamese.number(credit,0)+" ₫ từ gói hiện tại",14,Font.PLAIN,Theme.MUTED));
                var payable=Theme.label("",17,Font.BOLD,Theme.BRAND);
                Runnable update=()->{
                    var selected=(PlanOption)planBox.getSelectedItem();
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
            var payment=new JComboBox<String>(java.util.Arrays.stream(data.branch().path("payment_methods").asText().split(","))
                    .filter(method->List.of("CASH","TRANSFER").contains(method)).toArray(String[]::new));
            fields.add(new JLabel("Thanh toán bằng"));
            payment.setRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus) {
                    return super.getListCellRendererComponent(list,value==null?"Chọn phương thức":
                            Vietnamese.option("payment_method",value.toString()),index,selected,focus);
                }
            });
            fields.add(Theme.input(payment));
            form.add(fields,BorderLayout.CENTER);
            var footer=Theme.panel(new FlowLayout(FlowLayout.RIGHT));
            var cancel=Theme.button("Đóng",false);
            cancel.addActionListener(e->dialog.dispose());
            var submit=Theme.button(renewal?"Xác nhận gia hạn":upgrade?"Xác nhận chuyển gói":"Xác nhận mua",true);
            String requestKey=java.util.UUID.randomUUID().toString();
            footer.add(cancel);
            footer.add(submit);
            form.add(footer,BorderLayout.SOUTH);
            submit.addActionListener(e->{
                if(payment.getSelectedItem()==null) {window.message("Chọn phương thức thanh toán.");return;}
                var selected=(PlanOption)planBox.getSelectedItem();
                var request=new LinkedHashMap<String,Object>();
                request.put("member_id",member.path("id").asLong());
                request.put("plan_id",selected.plan().path("id").asLong());
                request.put("payment_method",payment.getSelectedItem().toString());
                request.put("request_key",requestKey);
                if(renewal) request.put("renewed_from_id",member.path("current_membership_id").asLong());
                if(upgrade) request.put("upgraded_from_id",member.path("current_membership_id").asLong());
                window.run(()->service.action(upgrade?"/memberships/upgrade":"/memberships",request),result->{
                    dialog.dispose();
                    new PaymentCheckout(window,service,result,saved).open();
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
    private static final class DetailSections extends JPanel implements Scrollable {
        DetailSections() {
            super(new BorderLayout(0,16));
            setOpaque(false);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visible,int orientation,int direction) { return 24; }
        @Override public int getScrollableBlockIncrement(Rectangle visible,int orientation,int direction) {
            return Math.max(24,visible.height-24);
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
    private record PlanOption(JsonNode plan) {
        @Override public String toString() {
            return plan.path("name").asText()+" · "+Vietnamese.format("list_price_vnd",plan.path("list_price_vnd"))
                    +" · "+Vietnamese.option("access_windows",plan.path("access_windows").asText());
        }
    }
}
