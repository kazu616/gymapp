package vn.gymapp.client.view.common;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.text.Normalizer;
import java.util.*;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import vn.gymapp.client.view.Window;

public final class LocalTableFilter {
    private List<Map<String,String>> filters=List.of();
    private final JButton button=Theme.button("Bộ lọc",false);
    private final JLabel count=Theme.label("",12,Font.PLAIN,Theme.MUTED);
    private final JTable table;
    private final List<String> fields;
    private final Supplier<JsonNode> rows;

    public LocalTableFilter(Window owner,JTable table,String page,List<String> fields,Supplier<JsonNode> rows) {
        this.table=table;this.fields=fields;this.rows=rows;
        button.addActionListener(e->TableFilters.edit(owner,page,fields,filters,selected->{filters=selected;apply();}));
        table.addPropertyChangeListener("model",e->apply());
    }
    public JPanel controls() {
        JPanel bar = Theme.panel(new FlowLayout(FlowLayout.LEFT,6,0));bar.add(button);
        JButton clear = Theme.button("Xóa lọc",false);clear.addActionListener(e->{filters=List.of();apply();});
        bar.add(clear);bar.add(count);return bar;
    }
    private void apply() {
        button.setText(filters.isEmpty()?"Bộ lọc":"Bộ lọc ("+filters.size()+")");
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<DefaultTableModel>((DefaultTableModel)table.getModel());
        sorter.setRowFilter(new RowFilter<>() {
            @Override public boolean include(Entry<? extends DefaultTableModel,? extends Integer> entry) {
                if(rows.get()==null) return filters.isEmpty();
                JsonNode row = rows.get().get(entry.getIdentifier());
                return filters.stream().allMatch(filter->matches(row.path(filter.get("field")),filter));
            }
        });
        table.setRowSorter(sorter);count.setText(table.getRowCount()+" / "+table.getModel().getRowCount()+" dòng");
    }
    private static boolean matches(JsonNode node,Map<String,String> f) {
        String raw=Vietnamese.raw(node),value=f.getOrDefault("value",""),operator=f.get("operator");
        if(operator.equals("empty")) return raw.isEmpty();
        if(operator.equals("notempty")) return !raw.isEmpty();
        if(raw.isEmpty()) return false;
        if(node.isBoolean()) raw=Boolean.toString(node.asBoolean());
        if(Vietnamese.dateOrTime(f.get("field")) && value.matches("\\d{4}-\\d{2}-\\d{2}") && raw.length()>=10) raw=raw.substring(0,10);
        if(operator.equals("contains")) return normalized(raw).contains(normalized(value));
        int comparison=compare(raw,value,node.isNumber());
        return switch(operator) {
            case "eq" -> comparison==0;
            case "gte" -> comparison>=0;
            case "lte" -> comparison<=0;
            case "between" -> comparison>=0 && compare(raw,f.getOrDefault("end",""),node.isNumber())<=0;
            default -> false;
        };
    }
    private static int compare(String a,String b,boolean numeric) {
        if(numeric) try {return new java.math.BigDecimal(a).compareTo(new java.math.BigDecimal(b));}
        catch(NumberFormatException e) { return -1; }
        return normalized(a).compareTo(normalized(b));
    }
    private static String normalized(String text) {
        return Normalizer.normalize(text,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replace('đ','d');
    }
}
