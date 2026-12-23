package vn.gymapp.client.view;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import vn.gymapp.client.data.ApiClient.ApiError;
import vn.gymapp.client.service.GymService;
import vn.gymapp.client.dto.request.*;
import vn.gymapp.client.dto.response.BankResponse;
import vn.gymapp.client.dto.response.SavedResponse;
import static vn.gymapp.client.view.CatalogView.Page;

public final class Window extends JFrame {
    private final GymService service;
    private final List<CatalogView> catalogs=new ArrayList<>();
    private GymService.User user;
    private BranchProfile branchProfile;
    private DayPassView dayPassView;

    public Window(GymService service) throws Exception {
        super("GymApp");
        Theme.install();
        this.service=service;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(940,620));
        var screen=GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1440,screen.width),Math.min(920,screen.height));
        setLocationRelativeTo(null);
        loginPanel();
    }

    GymService.User user() { return user; }

    private void loginPanel() {
        user=null;
        branchProfile=null;
        dayPassView=null;
        catalogs.clear();
        var pane=new JPanel(new GridLayout(1,2));
        var brand=new JPanel(new GridBagLayout());
        brand.setBackground(Theme.NAV);
        var intro=Theme.panel(new GridLayout(0,1,0,12));
        intro.add(Theme.label("GymApp",48,Font.BOLD,Theme.WHITE));
        intro.add(Theme.label("Quản lý phòng tập và hội viên",20,Font.PLAIN,Theme.NAV_TEXT));
        brand.add(intro);
        pane.add(brand);
        var area=new JPanel(new GridBagLayout());
        var form=Theme.card(new BorderLayout(0,24));
        var title=Theme.panel(new GridLayout(0,1,0,5));
        title.add(Theme.label("Đăng nhập",32,Font.BOLD,Theme.INK));
        title.add(Theme.label("Nhập tài khoản được cấp để vào hệ thống.",14,Font.PLAIN,Theme.MUTED));
        form.add(title,BorderLayout.NORTH);
        var fields=Theme.panel(new GridLayout(0,1,0,8));
        var username=Theme.input(new JTextField(24));
        var password=Theme.input(new JPasswordField(24));
        fields.add(new JLabel("Tên đăng nhập"));
        fields.add(username);
        fields.add(new JLabel("Mật khẩu"));
        fields.add(password);
        form.add(fields,BorderLayout.CENTER);
        var enter=Theme.button("Đăng nhập",true);
        form.add(enter,BorderLayout.SOUTH);
        area.add(form);
        pane.add(area);
        Runnable submit=()->{
            if(!enter.isEnabled()) return;
            String login=username.getText().strip();
            char[] chars=password.getPassword();
            String secret=new String(chars);
            Arrays.fill(chars,'\0');
            if(login.isBlank() || secret.isBlank()) { message("Nhập tên đăng nhập và mật khẩu."); return; }
            run(()->service.login(login,secret),u->{password.setText(""); user=u; dashboard();},enter);
        };
        enter.addActionListener(e->submit.run());
        show(pane);
        getRootPane().setDefaultButton(enter);
        SwingUtilities.invokeLater(username::requestFocusInWindow);
    }

    private void dashboard() {
        catalogs.clear();branchProfile=null;dayPassView=null;
        getRootPane().setDefaultButton(null);
        var content=new JPanel(new BorderLayout());
        var sidebar=new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(205,0));
        sidebar.setBackground(Theme.NAV);
        var brand=Theme.label("GymApp",26,Font.BOLD,Theme.WHITE);
        brand.setBorder(BorderFactory.createEmptyBorder(22,20,17,10));
        sidebar.add(brand,BorderLayout.NORTH);
        var nav=new JPanel();
        nav.setLayout(new BoxLayout(nav,BoxLayout.Y_AXIS));
        nav.setBackground(Theme.NAV);
        nav.setBorder(BorderFactory.createEmptyBorder(3,10,8,10));
        var navScroll=Theme.scroll(nav);
        navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        navScroll.getViewport().setBackground(Theme.NAV);
        sidebar.add(navScroll,BorderLayout.CENTER);
        content.add(sidebar,BorderLayout.WEST);

        var main=new JPanel(new BorderLayout());
        var header=new JPanel(new BorderLayout(12,0));
        header.setBackground(Theme.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.LINE),
                BorderFactory.createEmptyBorder(12,24,12,24)));
        var location=Theme.label(user.platform()?"Quản trị nền tảng":user.tenantAdmin()?"Quản trị đại lý":user.coach()?"Không gian huấn luyện viên":user.attendant()?"Quầy phòng tập":"Quản lý phòng tập",15,Font.BOLD,Theme.INK);
        var scope=Theme.panel(new BorderLayout(0,7));scope.add(location,BorderLayout.NORTH);
        if(user.tenantAdmin()) {
            var branches=Theme.input(new JComboBox<BranchOption>());
            branches.setPreferredSize(new Dimension(270,36));branches.setEnabled(false);
            run(service::availableBranches,rows->{
                branches.addItem(new BranchOption("","Toàn chuỗi"));
                for(var row:rows)branches.addItem(new BranchOption(row.path("id").asText(),row.path("name").asText()));
                for(int i=0;i<branches.getItemCount();i++)if(branches.getItemAt(i).id().equals(user.branchId()))branches.setSelectedIndex(i);
                branches.addActionListener(e->{
                    var choice=(BranchOption)branches.getSelectedItem();
                    if(choice==null || choice.id().equals(user.branchId()))return;
                    run(()->service.selectBranch(choice.id()),selected->{user=selected;dashboard();},branches);
                });
            },branches);
            scope.add(branches,BorderLayout.SOUTH);
        }
        header.add(scope,BorderLayout.WEST);
        var account=Theme.panel(new FlowLayout(FlowLayout.RIGHT,12,0));
        account.add(Theme.label(user.name()+"  ·  "+Vietnamese.option("role",user.role()),13,Font.PLAIN,Theme.MUTED));
        var logout=Theme.button("Đăng xuất",false);
        logout.addActionListener(e->run(()->{
            try { service.logout(); } catch(Exception ignored) {}
            return null;
        },x->loginPanel(),logout));
        account.add(logout);
        header.add(account,BorderLayout.EAST);
        main.add(header,BorderLayout.NORTH);
        var body=new JPanel(new BorderLayout(0,18));
        body.setBorder(BorderFactory.createEmptyBorder(20,24,24,24));
        var title=Theme.label("",31,Font.BOLD,Theme.INK);
        body.add(title,BorderLayout.NORTH);
        var layout=new CardLayout();
        var cards=Theme.panel(layout);
        body.add(cards,BorderLayout.CENTER);
        main.add(body,BorderLayout.CENTER);
        content.add(main,BorderLayout.CENTER);
        var navigation=new Navigation(nav,cards,layout,title);
        if(user.manager() || user.platform()) {
            navigation.group("Tổng quan");
            navigation.add("Báo cáo",new ReportView(this,service,user.platform()));
        }
        if(user.platform()) {
            navigation.group("Nền tảng");
            catalog(navigation,new Page("tenant","Đại lý","code legal_name tax_code billing_address representative_name representative_phone representative_email is_active",true));
            catalog(navigation,new Page("branch","Chi nhánh","tenant_id code name address opened_on opens_at closes_at bank_name bank_account_no bank_account_holder payment_methods is_active",true));
            catalog(navigation,new Page("license","Lịch sử giấy phép","",false));
            navigation.add("Cấp / thu hồi giấy phép",platformActions());
        } else if(user.tenantAdmin()) {
            navigation.group("Đại lý của tôi");
            catalog(navigation,new Page("tenant","Thông tin đại lý","legal_name tax_code billing_address representative_name representative_phone representative_email",true));
            catalog(navigation,new Page("branch","Các chi nhánh","code name address opened_on opens_at closes_at bank_name bank_account_no bank_account_holder payment_methods is_active",true));
            catalog(navigation,new Page("license","License của chuỗi","",false));
            if(!user.branchId().isBlank())branchWorkspace(navigation);
        } else if(user.coach()) {
            navigation.group("Công việc của tôi");
            navigation.add("Chấm công",new WorkAttendanceView(this,service));
            catalog(navigation,new Page("member","Học viên phụ trách","",false));
            catalog(navigation,new Page("plan","Gói tập và dịch vụ","",false));
        } else branchWorkspace(navigation);
        show(content);
        navigation.openFirst();
    }

    private record BranchOption(String id,String name) {
        @Override public String toString(){return name;}
    }

    private void branchWorkspace(Navigation navigation) {
            navigation.group(user.tenantAdmin()?"Chi nhánh đang chọn":"Vận hành");
            if(user.attendant())navigation.add("Chấm công",new WorkAttendanceView(this,service));
            navigation.add("Quét mã ra vào",scanPanel());
            boolean sales=user.manager() || user.attendant();
            if(sales) {dayPassView=new DayPassView(this,service);navigation.add("Vé tập ngày",dayPassView);}
            if(sales) navigation.add("Thanh toán",new PaymentHistory(this,service));
            catalog(navigation,new Page("member",user.attendant()?"Hội viên / bán gói":"Hội viên","full_name date_of_birth gender phone_e164 email address nfc_uid coach_staff_id note is_active",sales));
            if(user.manager()) {
                catalog(navigation,new Page("attendance","Lịch sử ra vào","",false));
                catalog(navigation,new Page("day-pass","Lịch sử vé ngày","",false));
                navigation.group("Danh mục");
                catalog(navigation,new Page("plan","Gói tập","code name kind duration_value duration_unit access_windows list_price_vnd service_ids description is_active",true));
                catalog(navigation,new Page("service","Dịch vụ","code name description is_active",true));
                navigation.group("Quản lý chi nhánh");
                catalog(navigation,new Page("staff","Nhân viên","full_name date_of_birth gender phone email address role monthly_salary_vnd hired_on shift_starts_at shift_ends_at username password is_active",true));
                catalog(navigation,new Page("equipment","Thiết bị","asset_code name model_name status unit_price_vnd purchased_on note",true));
                catalog(navigation,new Page("repair","Sửa chữa","equipment_id started_at finished_at cost_vnd note",true));
                catalog(navigation,new Page("cost","Điện nước và chi phí","period_month electricity_kwh electricity_rate_vnd water_m3 water_rate_vnd payroll_vnd other_operating_vnd note",true));
                branchProfile=new BranchProfile(this,service);
                navigation.add("Chi nhánh",branchProfile);
                if(!user.tenantAdmin())catalog(navigation,new Page("license","Giấy phép chi nhánh","",false));
                navigation.add("Số lượng thiết bị",equipmentPanel());
            }
    }

    private void catalog(Navigation navigation,Page page) {
        var view=new CatalogView(this,service,page);
        catalogs.add(view);
        navigation.add(page.label(),view);
    }

    private JPanel platformActions() {
        var panel=actionList();
        action(panel,"Tạo chủ đại lý","tenant_id full_name username password",fields->{
            String tenant=pathId(fields.remove("tenant_id"));
            return service.createOwner(tenant, new CreateAccountRequest(
                    (String) fields.get("full_name"), (String) fields.get("username"), (String) fields.get("password")));
        });
        action(panel,"Tạo quản lý chi nhánh","branch_id full_name username password",fields->{
            String branch=pathId(fields.remove("branch_id"));
            return service.createManager(branch, new CreateAccountRequest(
                    (String) fields.get("full_name"), (String) fields.get("username"), (String) fields.get("password")));
        });
        action(panel,"Cấp giấy phép","branch_id starts_at expires_at amount_vnd payment_method",fields->{
            String branch=pathId(fields.remove("branch_id"));
            return service.issueLicense(branch, new IssueLicenseRequest(
                    (String) fields.get("starts_at"), (String) fields.get("expires_at"),
                    fields.get("amount_vnd") == null ? null : new java.math.BigDecimal(fields.get("amount_vnd").toString()),
                    (String) fields.get("payment_method")));
        });
        action(panel,"Thu hồi giấy phép","license_id note",fields->{
            String license=pathId(fields.remove("license_id"));
            service.revokeLicense(license, new RevokeLicenseRequest((String) fields.get("note")));
            return null;
        });
        return panel;
    }

    private JPanel scanPanel() {
        var panel=Theme.panel(new BorderLayout());
        var card=Theme.card(new BorderLayout(0,14));
        var input=Theme.input(new JTextField(22));
        input.getAccessibleContext().setAccessibleName("Mã ra vào");
        var scan=Theme.button("Ghi lượt",true);
        var result=Theme.label("Quét NFC, QR hoặc nhập mã rồi nhấn Enter.",14,Font.PLAIN,Theme.MUTED);
        var controls=actions();
        controls.add(input);
        controls.add(scan);
        card.add(Theme.label("Mã hội viên / khách tập ngày / nhân viên",17,Font.BOLD,Theme.INK),BorderLayout.NORTH);
        card.add(controls,BorderLayout.CENTER);
        card.add(result,BorderLayout.SOUTH);
        panel.add(card,BorderLayout.NORTH);
        Runnable submit=()->{
            if(!scan.isEnabled()) return;
            String code=input.getText().strip();
            if(code.isBlank()) return;
            input.selectAll();
            run(()->service.scan(code),response->{
                String action=response.action();
                String message=switch(action) {
                    case "CHECK_IN" -> "Đã ghi giờ vào";
                    case "CHECK_OUT" -> "Đã ghi giờ ra";
                    default -> "Đã bỏ qua lần đọc trùng";
                };
                result.setText(message+"  ·  Mã lượt "+response.id());
                result.setForeground(action.equals("IGNORED")?Theme.AMBER:Theme.GREEN);
                input.setText("");
                input.requestFocusInWindow();
                updated();
            },scan);
        };
        input.addActionListener(e->submit.run());
        scan.addActionListener(e->submit.run());
        return panel;
    }

    private JPanel equipmentPanel() {
        var panel=Theme.card(new BorderLayout(10,10));
        var controls=actions();
        var fetch=Theme.button("Tải số lượng",true);
        var table=new JTable();
        Theme.table(table);
        controls.add(fetch);
        var equipmentRows=new java.util.concurrent.atomic.AtomicReference<JsonNode>();
        controls.add(new LocalTableFilter(this,table,"equipment",List.of("name","model_name","status","quantity","total_vnd"),equipmentRows::get).controls());
        panel.add(controls,BorderLayout.NORTH);
        panel.add(Theme.scroll(table),BorderLayout.CENTER);
        fetch.addActionListener(e->run(service::equipment,items->{
            var rows = Vietnamese.node(items);
            equipmentRows.set(rows);
            var model=readOnly("Thiết bị","Mẫu thiết bị","Trạng thái","Số lượng","Tổng giá trị");
            for(var row:rows) model.addRow(List.of("name","model_name","status","quantity","total_vnd")
                    .stream().map(key->Vietnamese.format(key,row.path(key))).toArray());
            table.setModel(model);
        },fetch));
        return panel;
    }

    private DefaultTableModel readOnly(String... columns) {
        return new DefaultTableModel(columns,0) {
            @Override public boolean isCellEditable(int row,int column) { return false; }
        };
    }

    private void action(JPanel panel,String label,String inputs,Command command) {
        var button=Theme.button(label,panel.getComponentCount()==0);
        var row=Theme.card(new BorderLayout());
        row.add(button,BorderLayout.WEST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE,68));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(e->form(label,"",List.of(inputs.split(" ")),null,command,this::updated));
        panel.add(row);
        panel.add(Box.createVerticalStrut(8));
    }

    private JPanel actionList() {
        var panel=Theme.panel(null);
        panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS));
        return panel;
    }

    private JPanel actions() { return Theme.panel(new FlowLayout(FlowLayout.LEFT,8,0)); }

    private void show(JPanel panel) {
        setContentPane(panel);
        revalidate();
        repaint();
    }

    void updated() {
        catalogs.forEach(CatalogView::invalidateData);
        if(branchProfile!=null)branchProfile.invalidateData();
        if(dayPassView!=null)dayPassView.invalidateData();
    }

    @FunctionalInterface
    interface Command { SavedResponse execute(Map<String,Object> fields) throws Exception; }

    void form(String title,String resource,List<String> names,JsonNode row,Command command,Runnable complete) {
        if(names.contains("bank_name")) {
            run(service::banks,banks->form(title,resource,names,row,command,complete,banks));return;
        }
        form(title,resource,names,row,command,complete,null);
    }

    private void form(String title,String resource,List<String> names,JsonNode row,Command command,Runnable complete,List<BankResponse> banks) {
        var dialog=new JDialog(this,title,true);
        var fields=new LinkedHashMap<String,java.util.function.Supplier<String>>();
        var form=new JPanel(new GridBagLayout());
        form.setBackground(Theme.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(16,20,16,20));
        int index=0;
        for(String name:names) {
            String initial=row==null?"":Vietnamese.raw(row.path(name));
            if(name.equals("is_active") && !initial.isEmpty()) initial=Boolean.toString(row.path(name).asBoolean());
            var options=Vietnamese.options(name);
            JComponent editor;
            if(name.equals("bank_name") && banks!=null) {
                var combo=Theme.input(new JComboBox<Option>());
                combo.addItem(new Option("","Chưa cấu hình"));
                String selected="";
                for(var bank:banks) {
                    String shortName=bank.shortName();
                    combo.addItem(new Option(shortName,shortName+" · "+bank.bin()));
                    if(List.of(shortName,bank.code(),bank.name(),bank.bin()).stream().anyMatch(initial::equalsIgnoreCase)) selected=shortName;
                }
                if(!initial.isEmpty() && selected.isEmpty()) {combo.addItem(new Option(initial,initial));selected=initial;}
                for(int i=0;i<combo.getItemCount();i++) if(combo.getItemAt(i).value().equals(selected)) combo.setSelectedIndex(i);
                fields.put(name,()->((Option)combo.getSelectedItem()).value());editor=combo;
            } else if(options.isEmpty()) {
                var input=Theme.input(name.equals("password")?new JPasswordField(24):new JTextField(24));
                if(!name.equals("password")) input.setText(initial);
                fields.put(name,()->readInput(input));
                editor=input;
            } else {
                var combo=new JComboBox<Option>();
                for(String option:options) combo.addItem(new Option(option,Vietnamese.option(name,option)));
                if(!initial.isEmpty() && !options.contains(initial))
                    combo.addItem(new Option(initial,Vietnamese.option(name,initial)));
                for(int i=0;i<combo.getItemCount();i++) {
                    if(combo.getItemAt(i).value().equals(initial)) { combo.setSelectedIndex(i); break; }
                }
                fields.put(name,()->((Option)combo.getSelectedItem()).value());
                editor=Theme.input(combo);
            }
            var label=Theme.label(Vietnamese.label(resource,name),14,Font.BOLD,Theme.INK);
            label.setLabelFor(editor);
            var left=new GridBagConstraints();
            left.gridy=index;
            left.anchor=GridBagConstraints.WEST;
            left.insets=new Insets(5,0,5,16);
            form.add(label,left);
            var right=new GridBagConstraints();
            right.gridx=1;
            right.gridy=index++;
            right.weightx=1;
            right.fill=GridBagConstraints.HORIZONTAL;
            right.insets=new Insets(5,0,5,0);
            String hint=Vietnamese.hint(name);
            if(hint.isEmpty()) form.add(editor,right);
            else {
                var group=Theme.panel(new BorderLayout(0,4));
                group.add(editor,BorderLayout.NORTH);
                group.add(Theme.label(hint,11,Font.PLAIN,Theme.MUTED),BorderLayout.SOUTH);
                form.add(group,right);
            }
        }
        var buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,12));
        buttons.setBackground(Theme.WHITE);
        var save=Theme.button("Lưu thay đổi",true);
        var cancel=Theme.button("Đóng",false);
        buttons.add(cancel);
        buttons.add(save);
        cancel.addActionListener(e->dialog.dispose());
        save.addActionListener(e->{
            var values=new LinkedHashMap<String,Object>();
            fields.forEach((name,read)->{
                String value=read.get();
                if(!value.isEmpty()) values.put(name,value);
                else if(row!=null) values.put(name,null);
            });
            run(()->command.execute(values),result->{
                dialog.dispose();
                complete.run();
                message(result!=null && result.id()!=null?"Đã lưu. Mã "+result.id():"Đã thực hiện.");
            },save);
        });
        var scroll=Theme.scroll(form);
        scroll.setPreferredSize(new Dimension(550,Math.min(560,form.getPreferredSize().height)));
        var heading=Theme.label(title,20,Font.BOLD,Theme.INK);
        heading.setOpaque(true);
        heading.setBackground(Theme.WHITE);
        heading.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.LINE),
                BorderFactory.createEmptyBorder(12,20,12,20)));
        dialog.add(heading,BorderLayout.NORTH);
        dialog.add(scroll,BorderLayout.CENTER);
        dialog.add(buttons,BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(save);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private String pathId(Object id) {
        if(id==null || !id.toString().matches("[1-9][0-9]*")) throw new IllegalArgumentException("Cần một mã số dương.");
        return id.toString();
    }

    private record Option(String value,String label) {
        @Override public String toString() { return label; }
    }

    private String readInput(JTextField input) {
        if(!(input instanceof JPasswordField password)) return input.getText().strip();
        char[] chars=password.getPassword();
        try { return new String(chars); }
        finally { Arrays.fill(chars,'\0'); }
    }

    void message(String text) { JOptionPane.showMessageDialog(activeWindow(),text,"GymApp",JOptionPane.INFORMATION_MESSAGE); }

    private Component activeWindow() {
        var active=KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        return active==null?this:active;
    }

    <T> void run(Callable<T> work,Consumer<T> success,JComponent... controls) {
        for(var control:controls) control.setEnabled(false);
        var origin=user;
        new SwingWorker<T,Void>() {
            @Override protected T doInBackground() throws Exception { return work.call(); }
            @Override protected void done() {
                for(var control:controls) control.setEnabled(true);
                if(origin!=user) return;
                try { success.accept(get()); }
                catch(InterruptedException e) { Thread.currentThread().interrupt(); }
                catch(ExecutionException e) {
                    var cause=e.getCause();
                    if(cause instanceof ApiError error && error.status==401 && origin!=null) {
                        var active=activeWindow();
                        if(active instanceof JDialog dialog && dialog.getOwner()==Window.this) dialog.dispose();
                        loginPanel();
                    }
                    JOptionPane.showMessageDialog(activeWindow(),
                            Vietnamese.message(Objects.toString(cause.getMessage(),"Không thực hiện được yêu cầu.")),"GymApp",JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
