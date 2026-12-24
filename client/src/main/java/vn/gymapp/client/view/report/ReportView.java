package vn.gymapp.client.view.report;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import vn.gymapp.client.service.report.ReportService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.LocalTableFilter;
import vn.gymapp.client.view.common.MonthPicker;
import vn.gymapp.client.view.common.ScreenLifecycle;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.view.common.Vietnamese;

public final class ReportView extends JPanel implements ScreenLifecycle {
    @Override
    public void onOpen() {
        ensureLoaded();
    }

    private final Window window;
    private final ReportService reportService;
    private final boolean platform;
    private final ReportContent results=new ReportContent();
    private final List<JPanel> sections=new ArrayList<>();
    private final MonthPicker period=new MonthPicker(YearMonth.now());
    private final JButton fetch=Theme.button("Xem báo cáo",true);
    private boolean loaded;

    public ReportView(Window window, ReportService reportService,boolean platform) {
        super(new BorderLayout(0,14));
        setOpaque(false);
        this.window=window;
        this.reportService = reportService;
        this.platform=platform;
        JPanel bar = Theme.card(new BorderLayout());
        JPanel filters = Theme.panel(new FlowLayout(FlowLayout.LEFT,10,0));
        filters.add(Theme.label("Kỳ báo cáo",14,Font.BOLD,Theme.INK));
        filters.add(period.button());
        filters.add(fetch);
        bar.add(filters,BorderLayout.WEST);
        add(bar,BorderLayout.NORTH);
        JScrollPane scroll = Theme.scroll(results);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        results.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { adaptSections(); }
        });
        add(scroll,BorderLayout.CENTER);
        fetch.addActionListener(e->load());
    }

    void ensureLoaded() { if(!loaded && fetch.isEnabled()) load(); }

    private void load() {
        YearMonth selected = period.value();
        window.run(()->reportService.report(selected.toString()),data->{
            loaded=true;
            render(Vietnamese.node(data));
        },fetch,period.button());
    }

    private void render(JsonNode data) {
        results.removeAll();
        sections.clear();
        if(data.has("branch_count")) {
            JPanel scope = Theme.card(new BorderLayout());
            scope.add(Theme.label(data.path("tenant_name").asText()+" — Tổng hợp "+data.path("branch_count").asInt()+" chi nhánh",17,Font.BOLD,Theme.INK),BorderLayout.CENTER);
            append(scope);
        }
        JPanel totals = Theme.panel(new GridLayout(1,0,12,0));
        if(platform) {
            totals.add(metric(data,"license_revenue_vnd",Theme.BRAND));
            totals.add(metric(data,"license_sales",Theme.INK));
            append(totals);
        } else {
            totals.add(metric(data,"revenue_vnd",Theme.BRAND));
            totals.add(metric(data,"expenses_vnd",Theme.INK));
            totals.add(metric(data,"net_vnd",data.path("net_vnd").decimalValue().signum()<0?Theme.RED:Theme.GREEN));
            append(totals);
            if(data.path("branches").isArray())append(branchSummary(data));
            if(!data.path("monthly_cost_recorded").asBoolean()) {
                JPanel notice = Theme.card(new BorderLayout());
                notice.add(Theme.label("Chưa nhập chi phí tháng. Kết quả hiện tại chỉ trừ các khoản đã ghi nhận.",
                        13,Font.PLAIN,Theme.AMBER),BorderLayout.CENTER);
                append(notice);
            }
            JPanel finance = sectionGroup();
            finance.add(section("Doanh thu theo nguồn",data,List.of("membership_vnd","day_pass_vnd"),null));
            finance.add(section("Chi phí theo khoản",data,List.of("electricity_vnd","water_vnd","payroll_vnd",
                    "repairs_vnd","other_vnd"),null));
            append(finance);
            JPanel activity = sectionGroup();
            activity.add(section("Gia hạn hội viên",data,List.of("renewal_percent","renewal_cohort","renewed"),"renewals_final"));
            activity.add(section("Chuyển từ vé ngày sang gói dài hạn",data,List.of("conversion_percent",
                    "conversion_cohort","converted","unidentified_day_pass_bills"),"conversion_final"));
            append(activity);
        }
        results.add(Box.createVerticalGlue());
        adaptSections();
        results.revalidate();
        results.repaint();
    }

    private JPanel metric(JsonNode data,String key,Color color) {
        JPanel card = Theme.card(new GridLayout(2,1,0,4));
        card.add(Theme.label(Vietnamese.label(key),14,Font.BOLD,Theme.MUTED));
        JLabel amount = Theme.label(Vietnamese.format(key,data.path(key)),27,Font.BOLD,color);
        amount.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                int size=27;
                while(size>15 && amount.getFontMetrics(Theme.font(size,Font.BOLD))
                        .stringWidth(amount.getText())>amount.getWidth()) size--;
                amount.setFont(Theme.font(size,Font.BOLD));
            }
        });
        card.add(amount);
        return card;
    }

    private JPanel branchSummary(JsonNode data) {
        JPanel card = Theme.card(new BorderLayout(0,10));
        card.add(Theme.label("Kết quả theo chi nhánh",17,Font.BOLD,Theme.INK),BorderLayout.NORTH);
        DefaultTableModel model = new javax.swing.table.DefaultTableModel(new String[]{"Chi nhánh","Doanh thu","Chi phí","Lợi nhuận"},0){
            @Override public boolean isCellEditable(int r,int c){return false;}
        };
        for(JsonNode branch:data.path("branches"))model.addRow(new Object[]{branch.path("branch_name").asText(),
                Vietnamese.format("revenue_vnd",branch.path("revenue_vnd")),Vietnamese.format("expenses_vnd",branch.path("expenses_vnd")),
                Vietnamese.format("net_vnd",branch.path("net_vnd"))});
        JTable table = new javax.swing.JTable(model);Theme.table(table);
        JPanel heading = Theme.panel(new BorderLayout(0,8));
        heading.add(Theme.label("Kết quả theo chi nhánh",17,Font.BOLD,Theme.INK),BorderLayout.NORTH);
        heading.add(new LocalTableFilter(window,table,"report",List.of("branch_name","revenue_vnd","expenses_vnd","net_vnd"),()->data.path("branches")).controls(),BorderLayout.SOUTH);
        card.add(heading,BorderLayout.NORTH);
        table.getColumnModel().getColumn(0).setPreferredWidth(260);
        JScrollPane scroll = Theme.scroll(table);scroll.setPreferredSize(new Dimension(600,45+data.path("branches").size()*38));
        card.add(scroll,BorderLayout.CENTER);return card;
    }

    private JPanel section(String title,JsonNode data,List<String> keys,String status) {
        JPanel card = Theme.card(new BorderLayout(0,10));
        JPanel header = Theme.panel(new BorderLayout(8,0));
        header.add(Theme.label(title,17,Font.BOLD,Theme.INK),BorderLayout.CENTER);
        if(status!=null)
            header.add(Theme.label(Vietnamese.format(status,data.path(status)),12,Font.BOLD,
                    data.path(status).asBoolean()?Theme.GREEN:Theme.AMBER),BorderLayout.EAST);
        card.add(header,BorderLayout.NORTH);
        JPanel rows = Theme.panel(new GridLayout(0,1));
        for(String key:keys) {
            JPanel row = Theme.panel(new BorderLayout(12,0));
            row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,Theme.LINE),
                    BorderFactory.createEmptyBorder(8,0,8,0)));
            row.add(Theme.label(Vietnamese.label(key),13,Font.PLAIN,Theme.MUTED),BorderLayout.CENTER);
            row.add(Theme.label(Vietnamese.format(key,data.path(key)),14,Font.BOLD,Theme.INK),BorderLayout.EAST);
            rows.add(row);
        }
        card.add(rows,BorderLayout.CENTER);
        return card;
    }

    private void append(JComponent panel) {
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMinimumSize(new Dimension(0,panel.getPreferredSize().height));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE,panel.getPreferredSize().height));
        results.add(panel);
        results.add(Box.createVerticalStrut(12));
    }

    private JPanel sectionGroup() {
        JPanel group = Theme.panel(new GridLayout(0,2,12,12));
        sections.add(group);
        return group;
    }

    private void adaptSections() {
        if(results.getWidth()==0) return;
        for(JPanel group:sections) {
            GridLayout layout = (GridLayout)group.getLayout();
            int columns=results.getWidth()>=810?2:1;
            if(layout.getColumns()!=columns) {
                layout.setColumns(columns);
                int height=group.getPreferredSize().height;
                group.setMinimumSize(new Dimension(0,height));
                group.setMaximumSize(new Dimension(Integer.MAX_VALUE,height));
                group.revalidate();
            }
        }
    }

    private static final class ReportContent extends JPanel implements Scrollable {
        ReportContent() {
            setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));
            setOpaque(false);
        }

        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle visible,int orientation,int direction) { return 22; }
        public int getScrollableBlockIncrement(Rectangle visible,int orientation,int direction) { return Math.max(22,visible.height-22); }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
