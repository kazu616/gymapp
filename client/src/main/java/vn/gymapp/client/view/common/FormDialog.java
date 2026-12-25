package vn.gymapp.client.view.common;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.*;
import vn.gymapp.client.model.dto.response.common.SavedResponse;
import vn.gymapp.client.model.dto.response.payment.BankResponse;
import vn.gymapp.client.service.payment.PaymentService;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;

public final class FormDialog {
    private final Window window;
    private final PaymentService paymentService;

    private final CatalogService catalog;

    public FormDialog(Window window, PaymentService paymentService, CatalogService catalog) {
        this.catalog = catalog;
        this.window = window;
        this.paymentService = paymentService;
    }

    @FunctionalInterface
    public interface Command { SavedResponse execute(Map<String,Object> fields) throws Exception; }

    public void open(String title,String resource,List<String> names,JsonNode row,Command command,Runnable complete) {
        if(names.contains("bank_name") || names.stream().anyMatch(ReferenceFields::supports)) {
            boolean manager = window.user().manager();
            window.run(() -> new FormOptions(names.contains("bank_name") ? paymentService.banks() : List.of(),
                    ReferenceFields.load(catalog, names, manager)),
                    options -> showDialog(title,resource,names,row,command,complete,options));
            return;
        }
        showDialog(title,resource,names,row,command,complete,new FormOptions(List.of(), Map.of()));
    }

    private record FormOptions(List<BankResponse> banks, Map<String,List<JsonNode>> references) {}

    private void showDialog(String title,String resource,List<String> names,JsonNode row,Command command,Runnable complete,FormOptions options) {
        JDialog dialog = new JDialog(window,title,true);
        LinkedHashMap<String, Supplier<String>> fields = new LinkedHashMap<String,java.util.function.Supplier<String>>();
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(16,20,16,20));
        int index=0;
        RequiredFields requirements = new RequiredFields(resource, row != null && !names.contains("period_month"), fields);
        for(String name:names) {
            JsonNode value = row == null ? null : row.path(name);
            String initial = value != null && value.isNumber()
                    ? value.decimalValue().toPlainString()
                    : Vietnamese.raw(value);
            if(name.equals("is_active") && !initial.isEmpty()) initial=Boolean.toString(row.path(name).asBoolean());
            JComponent editor = ReferenceFields.supports(name)
                    ? ReferenceFields.editor(name, initial, options.references().get(name), fields)
                    : createEditor(name, initial, options.banks(), fields);
            JLabel label = addField(form, resource, name, editor, index++);
            requirements.register(name, label, editor);
        }
        requirements.refresh();
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,12));
        buttons.setBackground(Theme.WHITE);
        boolean revoking = "license".equals(resource) && names.contains("note");
        boolean creatingAccount = resource.equals("branch-manager") || resource.equals("tenant-owner");
        JButton save = Theme.button(revoking ? "Xác nhận thu hồi" : creatingAccount ? "Tạo tài khoản" : "Lưu thay đổi",true);
        JButton cancel = Theme.button("Đóng",false);
        buttons.add(cancel);
        buttons.add(save);
        cancel.addActionListener(e->dialog.dispose());
        save.addActionListener(e->{
            LinkedHashMap<String, Object> values = new LinkedHashMap<String,Object>();
            for (Map.Entry<String,Supplier<String>> field : fields.entrySet()) {
                String name = field.getKey();
                String value;
                try {
                    value = field.getValue().get();
                } catch (java.time.DateTimeException error) {
                    window.message("Kiểm tra ngày và giờ của trường " + Vietnamese.label(resource, name) + ".");
                    return;
                }
                if (name.equals("cccd") && !value.isEmpty() && !value.matches("[0-9]{12}")) {
                    window.message("Số CCCD phải gồm đúng 12 chữ số hoặc để trống.");
                    return;
                }
                if (value.isBlank() && requirements.required(name)) {
                    window.message("Vui lòng nhập hoặc chọn " + Vietnamese.label(resource, name) + ".");
                    return;
                }
                if(!value.isEmpty()) values.put(name,value);
                else if(row!=null && row.has(name)) values.put(name,null);
            }
            window.run(()->command.execute(values),result->{
                dialog.dispose();
                complete.run();
                if (creatingAccount) {
                    window.message("Đã tạo tài khoản " + values.get("username") + ".");
                } else if ("staff".equals(resource)) {
                    window.message("Đã lưu thông tin nhân viên.");
                } else {
                    window.message("Đã thực hiện.");
                }
            },save);
        });
        JScrollPane scroll = Theme.scroll(form);
        int width = Math.min(window.getWidth() - 48, Math.max(560, form.getPreferredSize().width + 24));
        scroll.setPreferredSize(new Dimension(width,Math.min(510,form.getPreferredSize().height)));
        JLabel heading = Theme.label(title,20,Font.BOLD,Theme.INK);
        heading.setToolTipText(title);
        heading.setPreferredSize(new Dimension(width, 54));
        heading.setOpaque(true);
        heading.setBackground(Theme.WHITE);
        heading.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.LINE),
                BorderFactory.createEmptyBorder(12,20,12,20)));
        dialog.add(heading,BorderLayout.NORTH);
        dialog.add(scroll,BorderLayout.CENTER);
        dialog.add(buttons,BorderLayout.SOUTH);
        if (!revoking) dialog.getRootPane().setDefaultButton(save);
        dialog.pack();
        dialog.setLocationRelativeTo(window);
        dialog.setVisible(true);
    }

    private JComponent createEditor(String name, String initial, List<BankResponse> banks,
                                    Map<String, java.util.function.Supplier<String>> fields) {
        if (Vietnamese.calendarDate(name)) {
            DateSearchInput calendar = new DateSearchInput(initial, Vietnamese.label(name));
            if (!name.endsWith("_at")) {
                fields.put(name, calendar::value);
                return calendar;
            }
            JTextField time = Theme.input(new JTextField(6));
            time.setText(initial.length() > 10 ? initial.substring(11) : "00:00");
            time.setToolTipText("Giờ và phút (hh:mm)");
            JPanel pair = Theme.panel(new BorderLayout(8, 0));
            pair.add(calendar, BorderLayout.CENTER);
            pair.add(time, BorderLayout.EAST);
            fields.put(name, () -> {
                String date = calendar.value();
                return date.isEmpty() ? "" : date + "T" + java.time.LocalTime.parse(time.getText().strip());
            });
            return pair;
        }
        if (TextLimits.multiline(name)) {
            JTextArea area = Theme.input(new JTextArea(initial, 3, 22));
            fields.put(name, () -> area.getText().strip());
            return TextLimits.area(area, name);
        }
        if (MoneyField.supports(name)) {
            MoneyField amount = Theme.input(new MoneyField(initial));
            fields.put(name, amount::amount);
            return amount;
        }
        if (name.equals("period_month")) {
            YearMonth month = initial.isBlank() ? YearMonth.now() : YearMonth.from(LocalDate.parse(initial));
            MonthPicker picker = new MonthPicker(month);
            picker.button().setToolTipText("Chọn tháng ghi nhận chi phí");
            fields.put(name, () -> picker.value().atDay(1).toString());
            return picker.button();
        }
        List<String> options = Vietnamese.options(name);
        JComponent editor;
        if(name.equals("bank_name") && banks!=null) {
            JComboBox<Option> combo = Theme.input(new JComboBox<Option>());
            combo.addItem(new Option("","Chưa cấu hình"));
            String selected="";
            for(BankResponse bank:banks) {
                String shortName=bank.shortName();
                combo.addItem(new Option(shortName,shortName+" · "+bank.bin()));
                if(List.of(shortName,bank.code(),bank.name(),bank.bin()).stream().anyMatch(initial::equalsIgnoreCase)) selected=shortName;
            }
            if(!initial.isEmpty() && selected.isEmpty()) {combo.addItem(new Option(initial,initial));selected=initial;}
            for(int i=0;i<combo.getItemCount();i++) if(combo.getItemAt(i).value().equals(selected)) combo.setSelectedIndex(i);
            fields.put(name,()->((Option)combo.getSelectedItem()).value());editor=combo;
        } else if(options.isEmpty()) {
            JTextField input = Theme.input(name.equals("password")?new JPasswordField(18):new JTextField(18));
            if (!name.equals("password") && !TextLimits.isCode(name)) input.setText(initial);
            if (!Vietnamese.dateOrTime(name) && !name.endsWith("_vnd")
                    && !Set.of("water_m3", "electricity_kwh", "duration_value").contains(name)) TextLimits.attach(input, name);
            if (TextLimits.isCode(name)) input.setText(initial);
            fields.put(name,()->readInput(input));
            editor=input;
        } else {
            JComboBox<Option> combo = new JComboBox<Option>();
            for(String option:options) combo.addItem(new Option(option,Vietnamese.option(name,option)));
            if(!initial.isEmpty() && !options.contains(initial))
                combo.addItem(new Option(initial,Vietnamese.option(name,initial)));
            for(int i=0;i<combo.getItemCount();i++) {
                if(combo.getItemAt(i).value().equals(initial)) { combo.setSelectedIndex(i); break; }
            }
            fields.put(name,()->((Option)combo.getSelectedItem()).value());
            editor=Theme.input(combo);
        }
        return editor;
    }

    private JLabel addField(JPanel form, String resource, String name, JComponent editor, int index) {
        String caption = resource.equals("license") && name.equals("note") ? "Lý do thu hồi" : Vietnamese.label(resource,name);
        JLabel label = Theme.label(caption,14,Font.BOLD,Theme.INK);
        label.setLabelFor(editor);
        GridBagConstraints left = new GridBagConstraints();
        left.gridy=index;
        left.anchor=GridBagConstraints.WEST;
        left.insets=new Insets(5,0,5,16);
        form.add(label,left);
        GridBagConstraints right = new GridBagConstraints();
        right.gridx=1;
        right.gridy=index;
        right.weightx=1;
        right.fill=GridBagConstraints.HORIZONTAL;
        right.insets=new Insets(5,0,5,0);
        String hint = name.equals("period_month") ? "" : Vietnamese.hint(name);
        if (TextLimits.isCode(name)) hint = "Tự bỏ dấu và đổi khoảng trắng thành dấu gạch dưới (_).";
        if (name.equals("starts_at")) hint = "Để trống ngày để bắt đầu ngay khi cấp.";
        if (name.equals("password") && (resource.equals("branch-manager") || resource.equals("tenant-owner")))
            hint = "Tối thiểu 8 ký tự";
        if(hint.isEmpty()) form.add(editor,right);
        else {
            JPanel group = Theme.panel(new BorderLayout(0,4));
            group.add(editor,BorderLayout.NORTH);
            group.add(Theme.label(hint,11,Font.PLAIN,Theme.MUTED),BorderLayout.SOUTH);
            form.add(group,right);
        }
        return label;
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

}
