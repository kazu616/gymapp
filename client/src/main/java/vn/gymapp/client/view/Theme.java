package vn.gymapp.client.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

final class Theme {
    static final Color BG=new Color(0xF2F4FA);
    static final Color WHITE=Color.WHITE;
    static final Color INK=new Color(0x18253F);
    static final Color MUTED=new Color(0x50617A);
    static final Color LINE=new Color(0xDEE5F1);
    static final Color BRAND=new Color(0x3E4CD8);
    static final Color BRAND_LIGHT=new Color(0xE9ECFF);
    static final Color NAV=new Color(0x15223C);
    static final Color NAV_ACTIVE=new Color(0x293B69);
    static final Color NAV_TEXT=new Color(0xD7E1F4);
    static final Color GREEN=new Color(0x067657);
    static final Color RED=new Color(0xAB334D);
    static final Color AMBER=new Color(0x875300);
    static final Color STRIPE=new Color(0xF7F9FD);

    private Theme() {}

    static void install() throws UnsupportedLookAndFeelException,ClassNotFoundException,InstantiationException,IllegalAccessException {
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        var defaults=UIManager.getDefaults();
        for(Object key:defaults.keySet()) {
            if(key.toString().endsWith(".font")) defaults.put(key,font(14,Font.PLAIN));
        }
        defaults.put("Panel.background",BG);
        defaults.put("Label.foreground",INK);
        defaults.put("OptionPane.background",WHITE);
        defaults.put("TextField.selectionBackground",BRAND_LIGHT);
        defaults.put("ToolTip.background",WHITE);
        defaults.put("ScrollBar.width",12);
    }

    static Font font(int size,int style) { return new Font("Segoe UI",style,size); }
    static JLabel label(String value,int size,int weight,Color color) {
        var label=new JLabel(value);
        label.setFont(font(size,weight));
        label.setForeground(color);
        return label;
    }
    static JPanel panel(LayoutManager layout) {
        var panel=new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }
    static JPanel card(LayoutManager layout) {
        var panel=new JPanel(layout) {
            @Override protected void paintComponent(Graphics g) {
                var paint=(Graphics2D)g.create();
                paint.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                paint.setColor(WHITE);
                paint.fillRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);
                paint.setColor(LINE);
                paint.drawRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);
                paint.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(17,19,17,19));
        return panel;
    }
    static <T extends JComponent> T input(T input) {
        input.setFont(font(14,Font.PLAIN));
        input.setBackground(WHITE);
        input.setForeground(INK);
        input.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),new EmptyBorder(7,10,7,10)));
        return input;
    }
    static JButton button(String value,boolean primary) {
        return button(value,primary?BRAND:WHITE,primary?WHITE:INK,primary?BRAND:LINE);
    }

    static JButton button(String value,Color fill,Color ink,Color border) {
        var button=new JButton(value) {
            @Override protected void paintComponent(Graphics g) {
                var p=(Graphics2D)g.create();
                p.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                var base=getBackground();
                p.setColor(!isEnabled() && !base.equals(NAV) && !base.equals(NAV_ACTIVE)?STRIPE:
                        getModel().isRollover()?(base.equals(WHITE)?BRAND_LIGHT:base.brighter()):base);
                p.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                p.setColor(hasFocus()?new Color(0x8595FF):border==null?base:border);
                p.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                p.dispose();
                super.paintComponent(g);
            }
        };
        button.setUI(new BasicButtonUI());
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setBorder(new EmptyBorder(9,13,9,13));
        button.setFont(font(14,Font.BOLD));
        button.setBackground(fill);
        button.setForeground(ink);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    static JScrollPane scroll(Component view) {
        var scroll=new JScrollPane(view);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        return scroll;
    }

    static void table(JTable table) {
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0,0));
        table.setFillsViewportHeight(true);
        table.setBackground(WHITE);
        table.setForeground(INK);
        table.setSelectionBackground(BRAND_LIGHT);
        table.setSelectionForeground(INK);
        table.setFont(font(14,Font.PLAIN));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var header=new JTableHeader(table.getColumnModel()) {
            @Override public Dimension getPreferredSize() {
                var preferred=super.getPreferredSize();
                int height=38;
                for(int i=0;i<getColumnModel().getColumnCount();i++) {
                    var column=getColumnModel().getColumn(i);
                    var renderer=column.getHeaderRenderer();
                    if(renderer==null) renderer=getDefaultRenderer();
                    var component=renderer.getTableCellRendererComponent(
                            getTable(),column.getHeaderValue(),false,false,-1,i);
                    component.setSize(Math.max(1,column.getWidth()),Integer.MAX_VALUE);
                    height=Math.max(height,component.getPreferredSize().height);
                }
                return new Dimension(preferred.width,height);
            }
        };
        table.setTableHeader(header);
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new WrappedHeader());
        table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable source,Object value,boolean selected,
                    boolean focused,int row,int col) {
                super.getTableCellRendererComponent(source,value,selected,focused,row,col);
                setBackground(selected?BRAND_LIGHT:row%2==0?WHITE:STRIPE);
                setForeground(INK);
                setFont(font(14,Font.PLAIN));
                setBorder(new EmptyBorder(0,12,0,12));
                setToolTipText(value==null?null:value.toString());
                return this;
            }
        });
    }

    private static final class WrappedHeader extends JTextArea implements TableCellRenderer {
        WrappedHeader() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setEditable(false);
            setOpaque(true);
            setBackground(new Color(0xEDF1FA));
            setForeground(INK);
            setFont(font(13,Font.BOLD));
            setBorder(new EmptyBorder(10,12,10,12));
        }

        @Override public Component getTableCellRendererComponent(JTable source,Object value,boolean selected,
                boolean focused,int row,int col) {
            String caption=value==null?"":value.toString();
            if(source.getRowSorter()!=null) {
                for(var sort:source.getRowSorter().getSortKeys())
                    if(sort.getColumn()==source.convertColumnIndexToModel(col) && sort.getSortOrder()!=SortOrder.UNSORTED)
                        caption+=sort.getSortOrder()==SortOrder.ASCENDING?"  ↑":"  ↓";
            }
            setText(caption);
            setSize(Math.max(1,source.getColumnModel().getColumn(col).getWidth()),Integer.MAX_VALUE);
            return this;
        }
    }
}
