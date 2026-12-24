package vn.gymapp.client.view.payment;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import vn.gymapp.client.model.dto.response.payment.BankQrResponse;
import vn.gymapp.client.model.dto.response.payment.PaymentResponse;
import vn.gymapp.client.model.enums.PaymentAction;
import vn.gymapp.client.model.enums.PaymentProvider;
import vn.gymapp.client.model.enums.PaymentStatus;
import vn.gymapp.client.service.payment.PaymentService;
import vn.gymapp.client.util.QrCodeImages;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.AccessCodeDialog;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.view.common.Vietnamese;

public final class PaymentCheckout {
    private final Window window;
    private final PaymentService paymentService;
    private final Runnable paid;
    private final JDialog dialog;
    private final JTextArea status=text("",15,Font.BOLD,Theme.INK,2);
    private final JButton confirm=Theme.button("Xác nhận đã nhận tiền",true);
    private final JButton cancel=Theme.button("Hủy đơn",false);
    private final JButton close=Theme.button("Đóng",false);
    private final JLabel qrImage=new JLabel();
    private final Timer poll;
    private PaymentResponse order;
    private boolean busy;
    private boolean completed;
    private final boolean cash;
    private final boolean manual;

    public PaymentCheckout(Window window, PaymentService paymentService,PaymentResponse order,Runnable paid) {
        this.window=window;this.paymentService = paymentService;this.order=order;this.paid=paid;
        cash=order.provider() == PaymentProvider.CASH;
        manual=cash || order.provider() == PaymentProvider.BANK_QR;
        dialog=new JDialog(window,cash?"Thu tiền tại quầy":"Chuyển khoản ngân hàng",true);
        dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        JPanel card = Theme.card(new BorderLayout(0,16));
        card.add(Theme.label(cash?"Thanh toán tiền mặt":"Chuyển khoản ngân hàng",23,Font.BOLD,Theme.INK),BorderLayout.NORTH);
        JPanel body = Theme.panel(new BorderLayout(0,12));
        JPanel summary = Theme.panel(new GridLayout(0,1,0,6));
        summary.add(Theme.label("Đơn thanh toán #"+order.id(),13,Font.PLAIN,Theme.MUTED));
        summary.add(Theme.label(Vietnamese.format("amount_vnd",Vietnamese.node(order.amountVnd())),28,Font.BOLD,Theme.BRAND));
        if(order.creditAmountVnd()!=null && order.creditAmountVnd().signum()>0)
            summary.add(Theme.label("Đã khấu trừ "+Vietnamese.format("credit_amount_vnd",Vietnamese.node(order.creditAmountVnd())),13,Font.PLAIN,Theme.MUTED));
        summary.add(Theme.label("Hạn xác nhận "+Vietnamese.format("expires_at",Vietnamese.node(order.expiresAt())),12,Font.PLAIN,Theme.MUTED));
        body.add(summary,BorderLayout.NORTH);
        if(!cash && order.bankQr()!=null) {
            BankQrResponse bank = order.bankQr();
            JPanel transfer = Theme.panel(new BorderLayout(18,0));
            qrImage.setIcon(new ImageIcon(QrCodeImages.image(bank.payload(),300)));
            transfer.add(qrImage,BorderLayout.WEST);
            JPanel details = Theme.panel(new BorderLayout(0,10));
            JPanel bankFields = Theme.panel(new GridBagLayout());
            int index=0;
            for(String key:java.util.List.of("bank_name","bank_account_no","bank_account_holder","content")) {
                JLabel label = Theme.label(key.equals("content")?"Nội dung chuyển khoản":Vietnamese.label(key),12,Font.PLAIN,Theme.MUTED);
                GridBagConstraints gc = new GridBagConstraints();gc.gridx=0;gc.gridy=index++;gc.weightx=1;gc.fill=GridBagConstraints.HORIZONTAL;
                gc.insets=new Insets(2,0,2,0);bankFields.add(label,gc);
                gc=new GridBagConstraints();gc.gridx=0;gc.gridy=index++;gc.weightx=1;gc.fill=GridBagConstraints.HORIZONTAL;
                gc.insets=new Insets(0,0,4,0);bankFields.add(text(switch (key) {
                    case "bank_name" -> bank.bankName();
                    case "bank_account_no" -> bank.bankAccountNo();
                    case "bank_account_holder" -> bank.bankAccountHolder();
                    default -> bank.content();
                },15,Font.BOLD,Theme.INK,2),gc);
            }
            details.add(bankFields,BorderLayout.CENTER);
            JButton copy = Theme.button("Sao chép thông tin",false);
            copy.addActionListener(e->Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection(
                    bank.bankName()+"\n"+bank.bankAccountNo()+"\n"+bank.bankAccountHolder()+
                    "\n"+order.amountVnd()+" VND\n"+bank.content()),null));
            details.add(copy,BorderLayout.SOUTH);transfer.add(details,BorderLayout.CENTER);body.add(transfer,BorderLayout.CENTER);
        }
        JPanel notes = Theme.panel(new BorderLayout(0,5));
        notes.add(status,BorderLayout.NORTH);
        notes.add(text(!manual?"Đơn thanh toán cổng cũ. Hủy đơn chờ và tạo lại bằng chuyển khoản QR.":cash?
                "Chỉ xác nhận sau khi đã nhận đủ tiền từ khách.":
                "Khách quét QR và kiểm tra người nhận trên ứng dụng ngân hàng. Nhân viên kiểm tra tiền đã vào tài khoản rồi xác nhận. Quét QR không tự kích hoạt gói.",
                13,Font.PLAIN,Theme.MUTED,cash?2:3),BorderLayout.CENTER);
        body.add(notes,BorderLayout.SOUTH);
        JScrollPane scroll = Theme.scroll(body);scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        card.add(scroll,BorderLayout.CENTER);
        JPanel buttons = Theme.panel(new FlowLayout(FlowLayout.RIGHT,8,0));buttons.add(close);buttons.add(cancel);buttons.add(confirm);
        card.add(buttons,BorderLayout.SOUTH);
        close.addActionListener(e->{if(!busy)dialog.dispose();});
        cancel.addActionListener(e->execute(PaymentAction.CANCEL));confirm.addActionListener(e->execute(PaymentAction.CONFIRM));
        poll=new Timer(4000,e->poll());
        dialog.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {if(!busy)dialog.dispose();}
            @Override public void windowClosed(WindowEvent e) {poll.stop();}
        });
        dialog.setContentPane(card);
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        dialog.setSize(Math.min(cash?640:820,screen.width-40),Math.min(cash?430:700,screen.height-40));
        dialog.setLocationRelativeTo(window);
    }

    private static JTextArea text(String value,int size,int style,Color color,int rows) {
        JTextArea area = new JTextArea(value);area.setFont(Theme.font(size,style));area.setForeground(color);area.setOpaque(false);
        area.setLineWrap(true);area.setWrapStyleWord(true);area.setEditable(false);area.setRows(rows);return area;
    }

    public void open() {update(order);if(completed)return;if(order.status() == PaymentStatus.PENDING)poll.start();dialog.setVisible(true);}

    private void execute(PaymentAction action) {
        if(busy || completed)return;busy=true;setControls();
        window.run(()->{
            try{return paymentService.paymentAction(order.id(),action);}
            finally{SwingUtilities.invokeLater(()->{busy=false;setControls();});}
        },this::update);
    }
    private void poll() {
        if(busy || completed || !dialog.isShowing())return;busy=true;
        window.run(()->{
            try{return paymentService.payment(order.id());}
            catch(Exception e){SwingUtilities.invokeLater(()->{poll.stop();status.setText("Mất kết nối máy chủ. Thử lại khi kết nối được khôi phục.");});throw e;}
            finally{SwingUtilities.invokeLater(()->{busy=false;setControls();});}
        },this::update);
    }
    private void update(PaymentResponse value) {
        if(completed)return;order=value;PaymentStatus state = order.status();status.setText(statusLabel(state));
        status.setForeground(state == PaymentStatus.SUCCEEDED?Theme.GREEN:state == PaymentStatus.PENDING?Theme.MUTED:Theme.AMBER);
        if(state == PaymentStatus.SUCCEEDED) {
            completed=true;poll.stop();dialog.dispose();paid.run();
            if(order.accessCode()!=null)AccessCodeDialog.show(window,"Mã hội viên ngày",order.accessCode(),
                    "Vé #"+order.dayPassId()+" · Ngày tập "+Vietnamese.format("visit_on",Vietnamese.node(order.visitOn())));
            else window.message("Đã xác nhận nhận tiền và cập nhật gói tập.");return;
        }
        qrImage.setVisible(state == PaymentStatus.PENDING);
        if(state != PaymentStatus.PENDING)poll.stop();else if(dialog.isShowing()&&!poll.isRunning())poll.start();setControls();
    }
    private void setControls() {
        boolean pending=order.status() == PaymentStatus.PENDING;close.setEnabled(!busy);cancel.setEnabled(!busy&&pending);
        confirm.setEnabled(!busy&&pending&&manual);
    }
    public static String statusLabel(String code) {
        try {
            return statusLabel(PaymentStatus.valueOf(code));
        } catch (IllegalArgumentException exception) {
            return "Đang kiểm tra thanh toán";
        }
    }

    private static String statusLabel(PaymentStatus status) {
        return switch(status) {
            case PENDING -> "Chờ nhân viên xác nhận nhận tiền";
            case SUCCEEDED -> "Đã xác nhận thanh toán";
            case FAILED -> "Thanh toán thất bại";
            case CANCELLED -> "Đơn đã hủy";
            case EXPIRED -> "Đã hết hạn xác nhận";
            case REQUIRES_REVIEW -> "Đã xác nhận nhận tiền, cần quản lý xử lý trước khi cấp gói";
            default -> "Đang kiểm tra thanh toán";
        };
    }
}
