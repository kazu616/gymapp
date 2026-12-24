package vn.gymapp.client.view.branch;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.ScreenLifecycle;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.view.common.Vietnamese;

public final class BranchProfile extends JPanel implements ScreenLifecycle {
    @Override
    public void onOpen() {
        ensureLoaded();
    }

    private static final List<String> INPUTS=List.of("name","address","opened_on","opens_at","closes_at",
            "bank_name","bank_account_no","bank_account_holder","payment_methods");
    private final Window window;
    private final CatalogService catalogService;
    private final Content content=new Content();
    private final JButton refresh=Theme.button("Tải lại",false);
    private final JButton edit=Theme.button("Chỉnh sửa thông tin",true);
    private JsonNode branch;
    private boolean dirty=true;

    public BranchProfile(Window window, CatalogService catalogService) {
        super(new BorderLayout(0,12));setOpaque(false);this.window=window;this.catalogService = catalogService;
        JPanel actions = Theme.panel(new FlowLayout(FlowLayout.RIGHT,8,0));actions.add(refresh);actions.add(edit);
        refresh.addActionListener(e->reload());edit.setEnabled(false);edit.addActionListener(e->edit());
        add(actions,BorderLayout.NORTH);
        JScrollPane scroll = Theme.scroll(content);scroll.getViewport().setBackground(Theme.BG);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll,BorderLayout.CENTER);
    }
    @Override public void invalidateData() {dirty=true;}
    void ensureLoaded() {if(dirty)reload();}
    private void reload() {
        edit.setEnabled(false);
        window.run(()->catalogService.get("branch",window.user().branchId()),data->{
            branch=data;dirty=false;render();edit.setEnabled(true);
        },refresh);
    }
    private void render() {
        content.removeAll();
        JPanel heading = Theme.card(new BorderLayout(0,6));
        heading.add(value(branch.path("name").asText(),24,Font.BOLD,2),BorderLayout.NORTH);
        heading.add(value(Vietnamese.format("address",branch.path("address")),14,Font.PLAIN,2),BorderLayout.CENTER);
        JLabel status = Theme.label(Vietnamese.format("is_active",branch.path("is_active")),13,Font.BOLD,
                branch.path("is_active").asBoolean()?Theme.GREEN:Theme.RED);
        heading.add(status,BorderLayout.SOUTH);append(heading);
        append(section("Thông tin phòng tập",List.of("code","opened_on","opens_at","closes_at"),false));
        append(section("Thông tin thanh toán",List.of("bank_name","bank_account_no","bank_account_holder","payment_methods"),true));
        content.add(Box.createVerticalGlue());content.revalidate();content.repaint();
    }
    private JPanel section(String title,List<String> fields,boolean bank) {
        JPanel card = Theme.card(new BorderLayout(0,12));
        card.add(Theme.label(title,17,Font.BOLD,Theme.INK),BorderLayout.NORTH);
        JPanel rows = Theme.panel(new GridBagLayout());int index=0;
        for(String field:fields) {
            JLabel label = Theme.label(Vietnamese.label("branch",field),13,Font.PLAIN,Theme.MUTED);
            GridBagConstraints left = new GridBagConstraints();left.gridx=0;left.gridy=index;left.anchor=GridBagConstraints.NORTHWEST;
            left.insets=new Insets(6,0,6,20);rows.add(label,left);
            GridBagConstraints right = new GridBagConstraints();right.gridx=1;right.gridy=index++;right.weightx=1;
            right.fill=GridBagConstraints.HORIZONTAL;right.insets=new Insets(4,0,4,0);
            String text=Vietnamese.raw(branch.path(field)).isBlank()?"Chưa cập nhật":Vietnamese.format(field,branch.path(field));
            rows.add(value(text,14,Font.BOLD,field.equals("bank_account_holder")?2:1),right);
        }
        card.add(rows,BorderLayout.CENTER);
        if(bank && List.of("bank_name","bank_account_no","bank_account_holder").stream().anyMatch(f->Vietnamese.raw(branch.path(f)).isBlank())) {
            JTextArea note = value("Cập nhật ngân hàng, số tài khoản và chủ tài khoản để khách có thể thanh toán bằng QR.",13,Font.PLAIN,2);
            note.setForeground(Theme.AMBER);card.add(note,BorderLayout.SOUTH);
        }
        return card;
    }
    private JTextArea value(String text,int size,int style,int rows) {
        JTextArea area = new JTextArea(text);area.setFont(Theme.font(size,style));area.setForeground(Theme.INK);
        area.setLineWrap(true);area.setWrapStyleWord(true);area.setEditable(false);area.setOpaque(false);area.setRows(rows);
        return area;
    }
    private void append(JPanel card) {
        card.setAlignmentX(LEFT_ALIGNMENT);card.setMaximumSize(new Dimension(Integer.MAX_VALUE,card.getPreferredSize().height));
        content.add(card);content.add(Box.createVerticalStrut(12));
    }
    private void edit() {
        if(branch==null)return;
        window.forms().open("Sửa thông tin chi nhánh","branch",INPUTS,branch,
                fields->catalogService.update("branch",window.user().branchId(),fields),()->{window.updated();reload();});
    }
    private static final class Content extends JPanel implements Scrollable {
        Content(){setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));setOpaque(false);}
        public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
        public int getScrollableUnitIncrement(Rectangle r,int orientation,int direction){return 20;}
        public int getScrollableBlockIncrement(Rectangle r,int orientation,int direction){return Math.max(20,r.height-30);}
        public boolean getScrollableTracksViewportWidth(){return true;}
        public boolean getScrollableTracksViewportHeight(){return false;}
    }
}
