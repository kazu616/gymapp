package vn.gymapp.client.view.payment;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import vn.gymapp.client.service.payment.PaymentService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.LocalTableFilter;
import vn.gymapp.client.view.common.ScreenLifecycle;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.view.common.Vietnamese;

public final class PaymentHistory extends JPanel implements ScreenLifecycle {
    @Override
    public void onOpen() {
        reload();
    }

    private final Window window;
    private final PaymentService paymentService;
    private final JTable table=new JTable();
    private final JButton refresh=Theme.button("Tải lại",false);
    private JsonNode orders;
    private final List<String> columns=List.of("order_code","member_code","intent","amount_vnd","payment_method","status","created_at");

    public PaymentHistory(Window window, PaymentService paymentService) {
        super(new BorderLayout(0,12));
        setOpaque(false);
        this.window=window;
        this.paymentService = paymentService;
        JPanel card = Theme.card(new BorderLayout(0,10));
        JPanel controls = Theme.panel(new FlowLayout(FlowLayout.LEFT,8,0));
        JButton open = Theme.button("Mở thanh toán",true);
        refresh.addActionListener(e->reload());
        open.addActionListener(e->open());
        controls.add(open);
        controls.add(refresh);
        controls.add(new LocalTableFilter(window,table,"payment",columns,()->orders).controls());
        card.add(controls,BorderLayout.NORTH);
        Theme.table(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        card.add(Theme.scroll(table),BorderLayout.CENTER);
        add(card,BorderLayout.CENTER);
    }

    void reload() {
        window.run(paymentService::payments,result->{
            orders=Vietnamese.node(result);
            DefaultTableModel model = new DefaultTableModel(columns.stream().map(key->key.equals("status")?"Trạng thái":Vietnamese.label(key)).toArray(),0) {
                @Override public boolean isCellEditable(int row,int column) { return false; }
            };
            for(JsonNode row:orders) model.addRow(columns.stream().map(key->{
                if(key.equals("status")) return PaymentCheckout.statusLabel(row.path(key).asText());
                if(key.equals("intent")) return switch(row.path(key).asText()) {
                    case "RENEW" -> "Gia hạn"; case "UPGRADE" -> "Chuyển gói"; case "DAY_PASS" -> "Vé tập ngày"; default -> "Mua gói";
                };
                return Vietnamese.format(key,row.path(key));
            }).toArray());
            table.setModel(model);
            for(int i=0;i<columns.size();i++) table.getColumnModel().getColumn(i).setPreferredWidth(i==5?360:160);
        },refresh);
    }

    private void open() {
        int index=table.getSelectedRow();
        if(index<0 || orders==null) {window.message("Chọn đơn thanh toán để xem.");return;}
        long id=orders.get(table.convertRowIndexToModel(index)).path("id").asLong();
        window.run(()->paymentService.payment(id),order->new PaymentCheckout(window, paymentService, order,()->{
            window.updated();
            reload();
        }).open());
    }
}
