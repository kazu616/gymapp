package vn.gymapp.client.view.common;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.text.Collator;
import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;

public abstract class BaseTableView extends JPanel implements ScreenLifecycle {
    protected final Window window;
    protected final CatalogService catalogService;
    private final String resource;
    private final String title;
    private final List<String> inputs;
    private final JPanel buttons = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
    protected final JTable table=new JTable();
    private final JTextField query=new JTextField(18);
    private final JLabel position=new JLabel();
    private final JLabel rowCount=Theme.label(" ",13,Font.PLAIN,Theme.MUTED);
    private final JButton previous=Theme.button("Trước",false);
    private final JButton next=Theme.button("Tiếp",false);
    private final JButton refresh=Theme.button("Tải lại",false);
    private final JButton filter=Theme.button("Bộ lọc",false);
    private final JLabel filterSummary=Theme.label("Chưa áp dụng bộ lọc",13,Font.PLAIN,Theme.MUTED);
    private List<java.util.Map<String,String>> filters=List.of();
    private List<Map<String,String>> scope = List.of();

    public final void restrictTo(String field, String id) {
        scope = List.of(Map.of("field", field, "operator", "eq", "value", id, "end", ""));
    }

    public final void rowActions(java.util.function.Consumer<JsonNode> click,
                                 java.util.function.BiConsumer<JsonNode,JPopupMenu> context) {
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 1 && SwingUtilities.isLeftMouseButton(event)) {
                    JsonNode row = rowAt(event);
                    if (row != null) click.accept(row);
                }
            }
            @Override public void mousePressed(java.awt.event.MouseEvent event) { popup(event); }
            @Override public void mouseReleased(java.awt.event.MouseEvent event) { popup(event); }

            private JsonNode rowAt(java.awt.event.MouseEvent event) {
                int index = table.rowAtPoint(event.getPoint());
                if (index < 0) return null;
                table.setRowSelectionInterval(index, index);
                return displayedRows.get(table.convertRowIndexToModel(index));
            }

            private void popup(java.awt.event.MouseEvent event) {
                if (!event.isPopupTrigger()) return;
                JsonNode row = rowAt(event);
                if (row == null) return;
                JPopupMenu menu = new JPopupMenu();
                context.accept(row, menu);
                if (menu.getComponentCount() > 0) menu.show(table, event.getX(), event.getY());
            }
        });
    }

    public final void addEditActions(JPopupMenu menu) {
        menu.addSeparator();
        item(menu, "Sửa thông tin", true, () -> edit(true));
        item(menu, "Ngừng / xóa", true, this::remove);
    }
    private int offset;
    private boolean dirty=true;
    private long revision;
    private final List<String> columns=new ArrayList<>();
    protected JsonNode displayedRows;

    protected BaseTableView(Window window, CatalogService catalogService, String resource,
                            String title, List<String> inputs) {
        super(new BorderLayout(0,12));
        setOpaque(false);
        this.window=window;
        this.catalogService = catalogService;
        this.resource = resource;
        this.title = title;
        this.inputs = inputs;
        JPanel body = Theme.card(new BorderLayout(0, 9));
        body.add(createToolbar(), BorderLayout.NORTH);
        body.add(createScrollableTable(), BorderLayout.CENTER);
        body.add(createPagination(), BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);
    }

    private JPanel createToolbar() {
        JPanel controls = Theme.panel(new BorderLayout(6, 0));
        controls.add(createSearchControls(), BorderLayout.CENTER);
        refresh.addActionListener(event -> reload());
        buttons.add(refresh);
        controls.add(buttons, BorderLayout.EAST);

        JPanel toolbar = Theme.panel(new BorderLayout(0,8));
        toolbar.add(controls,BorderLayout.NORTH);
        JPanel filterBar = Theme.panel(new FlowLayout(FlowLayout.LEFT,6,0));
        filterBar.add(filterSummary);
        JButton clearFilters = Theme.button("Xóa lọc",false);
        clearFilters.addActionListener(e->applyFilters(List.of()));
        filterBar.add(clearFilters);
        toolbar.add(filterBar,BorderLayout.SOUTH);
        return toolbar;
    }

    private JPanel createSearchControls() {
        JPanel search = Theme.panel(new FlowLayout(FlowLayout.LEFT,6,0));
        query.setColumns(10);
        query.getAccessibleContext().setAccessibleName("Tìm kiếm "+title);
        search.add(Theme.input(query));
        TextLimits.attach(query, "search");
        query.addActionListener(event -> searchFromFirstPage());
        JButton find = Theme.button("Tìm kiếm",false);
        find.addActionListener(event -> searchFromFirstPage());
        search.add(find);
        filter.addActionListener(e->TableFilters.edit(window,resource,List.copyOf(columns),filters,this::applyFilters));
        search.add(filter);
        return search;
    }

    private void searchFromFirstPage() {
        offset = 0;
        reload();
    }

    private JPanel createPagination() {
        previous.addActionListener(e->{ offset=Math.max(0,offset-100); reload(); });
        next.addActionListener(e->{ offset+=100; reload(); });
        next.setEnabled(false);
        previous.setEnabled(false);
        return new PaginationPanel(rowCount, previous, position, next);
    }

    private JScrollPane createScrollableTable() {
        Theme.table(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setDefaultRenderer(JsonNode.class,new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable source,Object value,boolean selected,
                    boolean focused,int row,int column) {
                String key=columns.get(source.convertColumnIndexToModel(column));
                JsonNode node = (JsonNode)value;
                String text = Vietnamese.format(key,node);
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
        JScrollPane scroller = Theme.scroll(table);
        scroller.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) { sizeTable(); }
        });
        return scroller;
    }

    @Override
    public void invalidateData() {
        revision++;
        dirty = true;
    }

    @Override public void onOpen() { if(dirty) reload(); }

    private void applyFilters(List<java.util.Map<String,String>> selected) {
        filters=selected;offset=0;
        filter.setText(filters.isEmpty()?"Bộ lọc":"Bộ lọc ("+filters.size()+")");
        filterSummary.setText(filters.isEmpty()?"Chưa áp dụng bộ lọc":"Đang áp dụng "+filters.size()+" điều kiện trên toàn bộ dữ liệu");
        filterSummary.setToolTipText(String.join(", ",filters.stream().map(f->Vietnamese.label(resource,f.get("field"))).toList()));
        reload();
    }

    protected void reload() {
        long request=++revision;
        String keyword=query.getText().strip();
        int currentOffset=offset;
        rowCount.setText("Đang tải dữ liệu…");
        List<Map<String, String>> currentFilters = new ArrayList<>(scope);
        currentFilters.addAll(filters);
        window.run(()->catalogService.list(resource,keyword,currentOffset,currentFilters),rows->{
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
        DefaultTableModel model = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r,int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return JsonNode.class; }
        };
        if(!rows.isEmpty()) {
            columns.clear();
            rows.get(0).fieldNames().forEachRemaining(columns::add);
            // Keep keys in displayedRows for commands, never in the table or its filters.
            columns.removeIf(field -> field.equals("id") || field.endsWith("_id") || field.equals("service_ids"));
            configureColumns(columns);
        }
        columns.forEach(key->model.addColumn(Vietnamese.label(resource,key)));
        if(!rows.isEmpty()) {
            for(JsonNode row:rows)
                model.addRow(columns.stream().map(row::path).toArray());
        }
        table.setModel(model);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        Collator collator = Collator.getInstance(Locale.forLanguageTag("vi-VN"));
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
            TableColumn column = table.getColumnModel().getColumn(i);
            String key=columns.get(i);
            int bodyWidth=switch(key) {
                case "name","full_name","legal_name","description","email","note","payment_methods" -> 212;
                case "is_active","status" -> 164;
                case "role","monthly_salary_vnd" -> 160;
                case "license_uuid" -> 355;
                case "branch_name","tenant_name","equipment_name","plan_name" -> 215;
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

    public final void item(JPopupMenu menu,String label,boolean enabled,Runnable action) {
        JMenuItem item = new JMenuItem(label);
        item.setFont(Theme.font(14,Font.PLAIN));
        item.setBorder(BorderFactory.createEmptyBorder(9,16,9,16));
        item.setEnabled(enabled);
        item.addActionListener(e->action.run());
        menu.add(item);
    }

    public final String title() {
        return title;
    }

    protected void configureColumns(List<String> columns) {}

    protected String keyField() {
        return "id";
    }

    protected List<String> formFields(boolean editing) {
        return inputs;
    }

    protected void prepareSubmission(java.util.Map<String, Object> form, boolean editing) {}

    protected final void addCreateButton() {
        JButton create = Theme.button("Thêm mới", true);
        create.addActionListener(event -> openCreateForm(create));
        buttons.add(create);
    }

    protected void openCreateForm(JButton create) {
        edit(false);
    }

    protected final void addEditButton() {
        JButton editButton = Theme.button("Sửa", false);
        editButton.addActionListener(event -> edit(true));
        buttons.add(editButton);
    }

    protected final void addRemoveButton(String label) {
        JButton removeButton = Theme.button(label, false);
        removeButton.addActionListener(event -> remove());
        buttons.add(removeButton);
    }

    protected final String selected() {
        int index=table.getSelectedRow();
        if(index<0) {
            window.message("Hãy chọn một dòng trong bảng.");
            return null;
        }
        JsonNode row = displayedRows.get(table.convertRowIndexToModel(index));
        return Vietnamese.raw(row.path(keyField()));
    }

    protected final void edit(boolean update) {
        String id=update?selected():null;
        if(update && id==null) return;
        if(update) window.run(()->catalogService.get(resource,id),data->showForm(id,data));
        else showForm(null,null);
    }

    protected final void showForm(String id,JsonNode data) {
        List<String> fields = formFields(id != null);
        window.forms().open((id==null?"Thêm ":"Sửa ")+title,resource,fields,data,form->{
            prepareSubmission(form, id != null);
            return id==null?catalogService.create(resource,form):catalogService.update(resource,id,form);
        },()->{window.updated(); reload();});
    }

    protected final void remove() {
        String id=selected();
        if(id==null || JOptionPane.showConfirmDialog(window,"Xác nhận xóa hoặc ngừng bản ghi đang chọn?",
                title,JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
        window.run(()->catalogService.remove(resource,id),x->{window.updated(); reload();});
    }
}
