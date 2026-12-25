package vn.gymapp.client.view.common;

import java.awt.*;
import java.time.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.payment.PaymentCheckout;

public final class TableFilters {
    private record Option(String value,String label) { @Override public String toString(){return label;} }
    private static final Set<String> TIMES=Set.of("opens_at","closes_at","shift_starts_at","shift_ends_at");

    public static void edit(Window owner,String page,List<String> columns,List<Map<String,String>> current,
            Consumer<List<Map<String,String>>> apply) {
        if(columns.isEmpty()){owner.message("Tải dữ liệu bảng trước khi tìm kiếm.");return;}
        JDialog dialog = new JDialog(owner,"Tìm kiếm theo cột",true);
        JPanel card = Theme.card(new BorderLayout(0,16));
        JPanel heading = Theme.panel(new GridLayout(0,1,0,5));
        heading.add(Theme.label("Tìm kiếm theo cột",22,Font.BOLD,Theme.INK));
        heading.add(Theme.label("Để trống để bỏ qua. Chỉ các cột ngày có khoảng từ – đến.",13,Font.PLAIN,Theme.MUTED));
        card.add(heading,BorderLayout.NORTH);
        JPanel form = Theme.panel(new GridBagLayout());ArrayList<Editor> editors = new ArrayList<Editor>();int row=0;
        for(String column:columns) {
            Map<String, String> saved = current.stream().filter(f->f.get("field").equals(column)).findFirst().orElse(Map.of());
            Editor editor = new Editor(page,column,saved);editors.add(editor);
            String name=Vietnamese.label(page,column);
            JLabel label = Theme.label(name.length()>27?"<html><div style='width:170px'>"+name+"</div></html>":name,13,Font.BOLD,Theme.INK);
            label.setPreferredSize(new Dimension(180,Math.max(36,label.getPreferredSize().height)));
            label.setLabelFor(editor.control);
            GridBagConstraints left = new GridBagConstraints();left.gridx=0;left.gridy=row;left.anchor=GridBagConstraints.NORTHWEST;
            left.insets=new Insets(9,0,9,16);form.add(label,left);
            GridBagConstraints right = new GridBagConstraints();right.gridx=1;right.gridy=row++;right.weightx=1;
            right.fill=GridBagConstraints.HORIZONTAL;right.insets=new Insets(5,0,5,0);form.add(editor.control,right);
        }
        JPanel top = Theme.panel(new BorderLayout());top.add(form,BorderLayout.NORTH);
        JScrollPane scroll = Theme.scroll(top);scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        card.add(scroll,BorderLayout.CENTER);
        JPanel footer = Theme.panel(new FlowLayout(FlowLayout.RIGHT,8,0));
        JButton clear = Theme.button("Xóa tất cả",false);clear.addActionListener(e->{apply.accept(List.of());dialog.dispose();});
        JButton close = Theme.button("Đóng",false);close.addActionListener(e->dialog.dispose());
        JButton search = Theme.button("Tìm kiếm",true);
        search.addActionListener(e->{
            ArrayList<Map<String, String>> filters = new ArrayList<Map<String,String>>();
            for(Editor editor:editors)try{
                Map<String, String> filter = editor.filter();if(filter!=null)filters.add(filter);
            }catch(DateTimeException|IllegalArgumentException error){
                owner.message("Kiểm tra ngày của "+Vietnamese.label(page,editor.field)+". Dùng dd/mm/yyyy và chọn ngày từ không sau ngày đến.");return;
            }
            apply.accept(List.copyOf(filters));dialog.dispose();
        });
        footer.add(clear);footer.add(close);footer.add(search);card.add(footer,BorderLayout.SOUTH);
        dialog.setContentPane(card);dialog.getRootPane().setDefaultButton(search);
        dialog.setSize(Math.min(820,owner.getWidth()-30),Math.min(650,owner.getHeight()-40));
        dialog.setLocationRelativeTo(owner);dialog.setVisible(true);
    }
    private static final class Editor {
        final String field;
        final JComponent control;
        DateSearchInput from,to;
        JTextField text;
        JComboBox<Option> choice;
        Editor(String page,String field,Map<String,String> saved) {
            this.field=field;
            if(date(field)) {
                String op=saved.getOrDefault("operator","");
                String first=op.equals("lte")?"":saved.getOrDefault("value","");
                String last=op.equals("lte")||op.equals("eq")?saved.getOrDefault("value",""):saved.getOrDefault("end","");
                from=new DateSearchInput(first,"Từ ngày "+Vietnamese.label(field));to=new DateSearchInput(last,"Đến ngày "+Vietnamese.label(field));
                JPanel pair = Theme.panel(new GridLayout(1,2,12,0));pair.add(datePart("Từ ngày",from));pair.add(datePart("Đến ngày",to));control=pair;
            } else {
                List<String> values = options(page,field);
                if(values.isEmpty()) {
                    String initial = saved.getOrDefault("value", "");
                    text = Theme.input(MoneyField.supports(field) ? new MoneyField(initial) : new JTextField(initial, 20));
                    if (!(text instanceof MoneyField) && !field.endsWith("_vnd") && !TIMES.contains(field))
                        TextLimits.attach(text, field);
                    text.setToolTipText("Nhập nội dung cần tìm; để trống để bỏ qua");control=text;
                } else {
                    choice=Theme.input(new JComboBox<Option>());choice.addItem(new Option("","Tất cả"));
                    for(String value:values) {
                        if(value.isEmpty()){choice.addItem(new Option("__EMPTY__","Chưa cập nhật"));continue;}
                        choice.addItem(new Option(value,page.equals("payment")&&field.equals("status")?PaymentCheckout.statusLabel(value):
                                field.equals("membership_status")?Vietnamese.format(field,new com.fasterxml.jackson.databind.node.TextNode(value)):Vietnamese.option(field,value)));
                    }
                    String selected=saved.getOrDefault("operator","").equals("empty")?"__EMPTY__":saved.getOrDefault("value","");
                    for(int i=0;i<choice.getItemCount();i++)if(choice.getItemAt(i).value().equals(selected))choice.setSelectedIndex(i);
                    control=choice;
                }
                control.getAccessibleContext().setAccessibleName("Tìm kiếm "+Vietnamese.label(field));
            }
        }
        Map<String,String> filter() {
            if(from!=null) {
                String first=from.value(),last=to.value();if(first.isEmpty()&&last.isEmpty())return null;
                if(!first.isEmpty()&&!last.isEmpty()&&LocalDate.parse(first).isAfter(LocalDate.parse(last)))throw new IllegalArgumentException();
                return Map.of("field",field,"operator",first.isEmpty()?"lte":last.isEmpty()?"gte":"between",
                        "value",first.isEmpty()?last:first,"end",last);
            }
            String value;
            if (text instanceof MoneyField amount) value = amount.amount();
            else if (text != null) value = text.getText().strip();
            else value = ((Option)choice.getSelectedItem()).value();
            if (value.isEmpty()) return null;
            if(value.equals("__EMPTY__"))return Map.of("field",field,"operator","empty","value","","end","");
            boolean list=field.equals("payment_methods")||field.equals("access_windows");
            return Map.of("field",field,"operator",choice!=null&&!list?"eq":"contains","value",value,"end","");
        }
        private JPanel datePart(String label,JComponent input) {
            JPanel part = Theme.panel(new BorderLayout(0,4));part.add(Theme.label(label,11,Font.PLAIN,Theme.MUTED),BorderLayout.NORTH);part.add(input,BorderLayout.CENTER);return part;
        }
    }
    private static boolean date(String field){return Vietnamese.dateOrTime(field)&&!TIMES.contains(field);}
    public static List<String> options(String page,String field) {
        if (field.equals("license_status")) return List.of("ACTIVE","SCHEDULED","EXPIRED","REVOKED");
        if(field.equals("payment_methods"))return List.of("CASH","TRANSFER","CARD");
        if(field.equals("access_windows"))return List.of("ALL_DAY","AM","PM");
        if(field.equals("payment_method")) return List.of("CASH","TRANSFER","CARD");
        if(page.equals("payment") && field.equals("status")) return List.of("PENDING","SUCCEEDED","FAILED","CANCELLED","EXPIRED","REQUIRES_REVIEW");
        if(field.equals("intent")) return List.of("PURCHASE","RENEW","UPGRADE","DAY_PASS");
        if(field.equals("membership_status")) return List.of("CURRENT","SCHEDULED","RENEWABLE","EXPIRED","NONE");
        return Vietnamese.options(field);
    }
}
