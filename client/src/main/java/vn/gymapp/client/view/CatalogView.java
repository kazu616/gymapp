package vn.gymapp.client.view;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import vn.gymapp.client.service.GymService;

final class CatalogView extends JPanel {
    record Page(String name,String label,String fields,boolean editable) {
        List<String> inputs() { return fields.isBlank()?List.of():List.of(fields.split(" ")); }
    }

    private final Window window;
    private final GymService service;
    private final Page page;
    private final JTable table=new JTable();
    private final JTextField query=new JTextField(18);
    private final JLabel position=new JLabel();
    private final JLabel rowCount=Theme.label(" ",13,Font.PLAIN,Theme.MUTED);
    private final JButton previous=Theme.button("Trước",false);
    private final JButton next=Theme.button("Tiếp",false);
    private final JButton refresh=Theme.button("Tải lại",false);
    private final JButton filter=Theme.button("Bộ lọc",false);
    private final JLabel filterSummary=Theme.label("Chưa áp dụng bộ lọc",13,Font.PLAIN,Theme.MUTED);
    private List<java.util.Map<String,String>> filters=List.of();
    private int offset;
    private boolean dirty=true;
    private long revision;
    private final List<String> columns=new ArrayList<>();
    private JsonNode displayedRows;

    CatalogView(Window window,GymService service,Page page) {
        super(new BorderLayout(0,12));
        setOpaque(false);
        this.window=window;
        this.service=service;
        this.page=page;
        var controls=Theme.panel(new BorderLayout(6,0));
        var search=Theme.panel(new FlowLayout(FlowLayout.LEFT,6,0));
        query.setColumns(14);
        query.getAccessibleContext().setAccessibleName("Tìm kiếm "+page.label());
        search.add(Theme.input(query));
        query.addActionListener(e->{ offset=0; reload(); });
        var find=Theme.button("Tìm kiếm",false);
        find.addActionListener(e->{ offset=0; reload(); });
        search.add(find);
        filter.addActionListener(e->TableFilters.edit(window,page.name(),List.copyOf(columns),filters,this::applyFilters));
        search.add(filter);
        controls.add(search,BorderLayout.CENTER);
        var buttons=Theme.panel(new FlowLayout(FlowLayout.RIGHT,6,0));
        previous.addActionListener(e->{ offset=Math.max(0,offset-100); reload(); });
        next.addActionListener(e->{ offset+=100; reload(); });
        refresh.addActionListener(e->reload());
        buttons.add(refresh);
        next.setEnabled(false);
        previous.setEnabled(false);
        if(page.editable()) {
            boolean ownerCompany=window.user().tenantAdmin() && page.name().equals("tenant");
            if(!ownerCompany && (!page.name().equals("branch") || window.user().platform() || window.user().tenantAdmin())) {
                var add=Theme.button("Thêm mới",true);
                add.addActionListener(e->edit(false));
                buttons.add(add);
            }
            var edit=Theme.button("Sửa",false);
            edit.addActionListener(e->edit(true));
            if(!page.name().equals("member")) buttons.add(edit);
            if(!ownerCompany && !List.of("repair","member").contains(page.name()) && (!page.name().equals("branch") || window.user().platform() || window.user().tenantAdmin())) {
                var remove=Theme.button(List.of("plan","service","member","staff","tenant","branch").contains(page.name())?"Ngừng / xóa":"Xóa",false);
                remove.addActionListener(e->remove());
                buttons.add(remove);
            }
        }
        controls.add(buttons,BorderLayout.EAST);
        var body=Theme.card(new BorderLayout(0,9));
        var toolbar=Theme.panel(new BorderLayout(0,8));
        toolbar.add(controls,BorderLayout.NORTH);
        var filterBar=Theme.panel(new FlowLayout(FlowLayout.LEFT,6,0));
        filterBar.add(filterSummary);
        var clearFilters=Theme.button("Xóa lọc",false);
        clearFilters.addActionListener(e->applyFilters(List.of()));
        filterBar.add(clearFilters);
        toolbar.add(filterBar,BorderLayout.SOUTH);
        body.add(toolbar,BorderLayout.NORTH);
        if(page.name().equals("plan"))table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if(e.getClickCount()==2 && SwingUtilities.isLeftMouseButton(e))planDetail();
            }
            @Override public void mousePressed(java.awt.event.MouseEvent e){popup(e);}
            @Override public void mouseReleased(java.awt.event.MouseEvent e){popup(e);}
            private void popup(java.awt.event.MouseEvent e) {
                if(!e.isPopupTrigger())return;
                int row=table.rowAtPoint(e.getPoint());if(row<0)return;
                table.setRowSelectionInterval(row,row);
                var menu=new JPopupMenu();item(menu,"Xem dịch vụ trong gói",true,()->planDetail());
                menu.show(table,e.getX(),e.getY());
            }
        });
        if(page.name().equals("member")) table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) { popup(e); }
            @Override public void mouseReleased(java.awt.event.MouseEvent e) { popup(e); }
            private void popup(java.awt.event.MouseEvent e) {
                if(!e.isPopupTrigger()) return;
                int index=table.rowAtPoint(e.getPoint());
                if(index<0 || displayedRows==null) return;
                table.setRowSelectionInterval(index,index);
                var member=displayedRows.get(table.convertRowIndexToModel(index));
                var menu=new JPopupMenu();
                item(menu,"Chi tiết",true,()->memberAction("detail"));
                if(page.editable()) {
                    menu.addSeparator();
                    if(member.path("can_buy").asBoolean()) item(menu,"Mua gói",true,()->memberAction("buy"));
                    if(!member.path("can_buy").asBoolean() || member.path("can_renew").asBoolean()) {
                        item(menu,"Gia hạn",member.path("can_renew").asBoolean(),()->memberAction("renew"));
                        item(menu,"Chuyển lên gói cao hơn",member.path("can_upgrade").asBoolean(),()->memberAction("upgrade"));
                    }
                    menu.addSeparator();
                    item(menu,"Sửa thông tin",true,()->edit(true));
                    item(menu,"Ngừng hội viên",true,()->remove());
                }
                menu.show(table,e.getX(),e.getY());
            }
        });
        Theme.table(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setDefaultRenderer(JsonNode.class,new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable source,Object value,boolean selected,
                    boolean focused,int row,int column) {
                String key=columns.get(source.convertColumnIndexToModel(column));
                var node=(JsonNode)value;
                var text=Vietnamese.format(key,node);
                super.getTableCellRendererComponent(source,text,selected,focused,row,column);
                setBorder(BorderFactory.createEmptyBorder(0,12,0,12));
                setBackground(selected?Theme.BRAND_LIGHT:row%2==0?Theme.WHITE:Theme.STRIPE);
                setForeground(key.equals("is_active") && node!=null && !node.isNull()
                        ? node.asBoolean()?Theme.GREEN:Theme.RED : text.equals("—")?Theme.MUTED:Theme.INK);
                setHorizontalAlignment(node!=null && node.isNumber() && !key.equals("id") && !key.endsWith("_id")?RIGHT:LEFT);
                setToolTipText(text.equals("—")?null:text);
                return this;
            }
        });
        var scroller=Theme.scroll(table);
        scroller.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) { sizeTable(); }
        });
        body.add(scroller,BorderLayout.CENTER);
        var footer=Theme.panel(new BorderLayout());
        footer.add(rowCount,BorderLayout.WEST);
        var pagination=Theme.panel(new FlowLayout(FlowLayout.RIGHT,8,0));
        pagination.add(previous);
        pagination.add(position);
        pagination.add(next);
        footer.add(pagination,BorderLayout.EAST);
        body.add(footer,BorderLayout.SOUTH);
        add(body,BorderLayout.CENTER);
    }

    void invalidateData() { dirty=true; }

    void ensureLoaded() { if(dirty) reload(); }

    private void applyFilters(List<java.util.Map<String,String>> selected) {
        filters=selected;offset=0;
        filter.setText(filters.isEmpty()?"Bộ lọc":"Bộ lọc ("+filters.size()+")");
        filterSummary.setText(filters.isEmpty()?"Chưa áp dụng bộ lọc":"Đang áp dụng "+filters.size()+" điều kiện trên toàn bộ dữ liệu");
        filterSummary.setToolTipText(String.join(", ",filters.stream().map(f->Vietnamese.label(page.name(),f.get("field"))).toList()));
        reload();
    }

    void reload() {
        long request=++revision;
        String keyword=query.getText().strip();
        int currentOffset=offset;
        rowCount.setText("Đang tải dữ liệu…");
        var currentFilters=filters;
        window.run(()->service.list(page.name(),keyword,currentOffset,currentFilters),rows->{
            if(request!=revision) return;
            if(rows.isEmpty() && currentOffset>0) {
                offset=Math.max(0,currentOffset-100);
                reload();
                return;
            }
            setRows(rows);
            dirty=false;
            position.setText("Trang "+(currentOffset/100+1));
            rowCount.setText(rows.isEmpty()?"Không tìm thấy bản ghi":rows.size()+" bản ghi trên trang này");
            previous.setEnabled(currentOffset>0);
            next.setEnabled(rows.size()==100);
        },refresh);
    }

    private void setRows(JsonNode rows) {
        displayedRows=rows;
        var model=new DefaultTableModel() {
            @Override public boolean isCellEditable(int r,int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return JsonNode.class; }
        };
        if(!rows.isEmpty()) {
            columns.clear();
            rows.get(0).fieldNames().forEachRemaining(columns::add);
            if(page.name().equals("member")) {
                columns.clear();
                columns.addAll(List.of("id","full_name","phone_e164","plan_name","plan_ends_at","membership_status","is_active"));
            }
            if(page.name().equals("plan") && window.user().coach()) {
                columns.clear();columns.addAll(List.of("code","name","duration_value","duration_unit","access_windows","list_price_vnd","is_active"));
            }
            if(!window.user().platform()) columns.remove("branch_id");
            if(page.name().equals("branch"))columns.remove("tenant_id");
        }
        columns.forEach(key->model.addColumn(Vietnamese.label(page.name(),key)));
        if(!rows.isEmpty()) {
            for(var row:rows)
                model.addRow(columns.stream().map(row::path).toArray());
        }
        table.setModel(model);
        var sorter=new TableRowSorter<>(model);
        var collator=Collator.getInstance(Locale.forLanguageTag("vi-VN"));
        for(int i=0;i<columns.size();i++) {
            String field=columns.get(i);
            sorter.setComparator(i,(JsonNode a,JsonNode b)->{
                if(a.isNumber() && b.isNumber()) return a.decimalValue().compareTo(b.decimalValue());
                if(Vietnamese.dateOrTime(field)) return Vietnamese.raw(a).compareTo(Vietnamese.raw(b));
                return collator.compare(Vietnamese.format(field,a),Vietnamese.format(field,b));
            });
        }
        table.setRowSorter(sorter);
        for(int i=0;i<table.getColumnCount();i++) {
            var column=table.getColumnModel().getColumn(i);
            String key=columns.get(i);
            int bodyWidth=switch(key) {
                case "name","full_name","legal_name","description","email","note","payment_methods" -> 212;
                case "is_active","status" -> 164;
                case "license_uuid" -> 295;
                default -> key.endsWith("_at")?175:120;
            };
            int headerWidth=table.getFontMetrics(Theme.font(13,Font.BOLD)).stringWidth(model.getColumnName(i))+52;
            column.setPreferredWidth(Math.max(bodyWidth,headerWidth));
        }
        sizeTable();
    }

    private void sizeTable() {
        if(!(table.getParent() instanceof JViewport viewport)) return;
        int preferred=java.util.Collections.list(table.getColumnModel().getColumns()).stream()
                .mapToInt(javax.swing.table.TableColumn::getPreferredWidth).sum();
        table.setAutoResizeMode(viewport.getWidth()>=preferred?JTable.AUTO_RESIZE_ALL_COLUMNS:JTable.AUTO_RESIZE_OFF);
    }

    private void item(JPopupMenu menu,String label,boolean enabled,Runnable action) {
        var item=new JMenuItem(label);
        item.setFont(Theme.font(14,Font.PLAIN));
        item.setBorder(BorderFactory.createEmptyBorder(9,16,9,16));
        item.setEnabled(enabled);
        item.addActionListener(e->action.run());
        menu.add(item);
    }

    private void memberAction(String action) {
        String id=selected();
        if(id==null) return;
        window.run(()->service.get("member",id),member->{
            var dialogs=new MemberDialogs(window,service,()->{window.updated();reload();});
            if(action.equals("detail")) dialogs.detail(member);
            else dialogs.purchase(member,action);
        });
    }

    private void planDetail() {
        String id=selected();if(id==null)return;
        window.run(()->service.get("plan",id),plan->PlanDialogs.show(window,plan));
    }

    private String selected() {
        int index=table.getSelectedRow();
        if(index<0) {
            window.message("Hãy chọn một dòng trong bảng.");
            return null;
        }
        var row=displayedRows.get(table.convertRowIndexToModel(index));
        return Vietnamese.raw(row.path(page.name().equals("cost")?"period_month":"id"));
    }

    private void edit(boolean update) {
        String id=update?selected():null;
        if(update && id==null) return;
        if(update) window.run(()->service.get(page.name(),id),data->showForm(id,data));
        else showForm(null,null);
    }

    private void showForm(String id,JsonNode data) {
        var fields=new java.util.ArrayList<>(page.inputs());
        if(id!=null && page.name().equals("cost")) fields.remove("period_month");
        if(page.name().equals("branch") && !window.user().platform()) {
            fields.remove("tenant_id");if(!window.user().tenantAdmin())fields.remove("is_active");
        }
        window.form((id==null?"Thêm ":"Sửa ")+page.label(),page.name(),fields,data,form->{
            if(id!=null && form.get("password")==null) form.remove("password");
            return id==null?service.create(page.name(),form):service.update(page.name(),id,form);
        },()->{window.updated(); reload();});
    }

    private void remove() {
        String id=selected();
        if(id==null || JOptionPane.showConfirmDialog(window,"Xác nhận xóa hoặc ngừng bản ghi "+id+"?",
                page.label(),JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
        window.run(()->service.remove(page.name(),id),x->{window.updated(); reload();});
    }
}
