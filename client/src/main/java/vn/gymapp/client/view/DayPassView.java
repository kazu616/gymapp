package vn.gymapp.client.view;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import vn.gymapp.client.service.GymService;

final class DayPassView extends JPanel {
    private final Window owner;
    private final GymService service;
    private final JLabel offer=Theme.label("Đang tải gói tập ngày…",20,Font.BOLD,Theme.INK);
    private final JLabel date=Theme.label("",14,Font.PLAIN,Theme.MUTED);
    private final JTextField phone=Theme.input(new JTextField(22));
    private final JComboBox<String> method=Theme.input(new JComboBox<>());
    private final JButton sell=Theme.button("Thanh toán và cấp mã",true);
    private final JButton refresh=Theme.button("Tải lại",false);
    private String requestKey=UUID.randomUUID().toString(),lastInput="";
    private boolean dirty=true;

    DayPassView(Window owner,GymService service) {
        super(new BorderLayout());setOpaque(false);this.owner=owner;this.service=service;
        var card=Theme.card(new BorderLayout(0,20));
        var heading=Theme.panel(new GridLayout(0,1,0,6));heading.add(offer);heading.add(date);card.add(heading,BorderLayout.NORTH);
        var fields=Theme.panel(new GridBagLayout());
        addField(fields,0,"Số điện thoại",phone);addField(fields,1,"Phương thức thanh toán",method);
        phone.getAccessibleContext().setAccessibleName("Số điện thoại khách tập ngày");phone.setToolTipText("Nhập số điện thoại người mua vé");
        method.setRenderer(new DefaultListCellRenderer(){
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){
                return super.getListCellRendererComponent(list,value==null?"":Vietnamese.option("payment_method",value.toString()),index,selected,focus);
            }
        });
        var center=Theme.panel(new BorderLayout(0,15));center.add(fields,BorderLayout.NORTH);
        var note=new JTextArea("Gói một ngày và ngày tập hôm nay được chọn tự động. Sau khi xác nhận đã nhận tiền, hệ thống cấp mã khách ngày và QR để vào phòng.");
        note.setLineWrap(true);note.setWrapStyleWord(true);note.setRows(3);note.setEditable(false);note.setOpaque(false);note.setFont(Theme.font(14,Font.PLAIN));note.setForeground(Theme.MUTED);
        center.add(note,BorderLayout.CENTER);card.add(center,BorderLayout.CENTER);
        var actions=Theme.panel(new FlowLayout(FlowLayout.RIGHT,8,0));actions.add(refresh);actions.add(sell);card.add(actions,BorderLayout.SOUTH);
        add(card,BorderLayout.NORTH);sell.setEnabled(false);refresh.addActionListener(e->reload());sell.addActionListener(e->sell());phone.addActionListener(e->{if(sell.isEnabled())sell();});
    }
    private void addField(JPanel form,int row,String name,JComponent input){
        var label=Theme.label(name,14,Font.BOLD,Theme.INK);label.setLabelFor(input);
        var gc=new GridBagConstraints();gc.gridx=0;gc.gridy=row;gc.anchor=GridBagConstraints.WEST;gc.insets=new Insets(5,0,5,20);form.add(label,gc);
        gc=new GridBagConstraints();gc.gridx=1;gc.gridy=row;gc.weightx=1;gc.fill=GridBagConstraints.HORIZONTAL;gc.insets=new Insets(5,0,5,0);form.add(input,gc);
    }
    void invalidateData(){dirty=true;}
    void ensureLoaded(){if(dirty)reload();}
    private void reload(){
        sell.setEnabled(false);owner.run(service::dayOffer,data->{
            dirty=false;offer.setText(data.path("plan_name").asText()+"  ·  "+Vietnamese.format("amount_vnd",data.path("amount_vnd")));
            date.setText("Ngày tập: "+Vietnamese.format("visit_on",data.path("visit_on")));
            Object selected=method.getSelectedItem();method.removeAllItems();for(var value:data.path("payment_methods"))method.addItem(value.asText());
            if(selected!=null)method.setSelectedItem(selected);sell.setEnabled(method.getItemCount()>0);
        },refresh);
    }
    private void sell(){
        String number=phone.getText().strip();if(number.isEmpty()){owner.message("Nhập số điện thoại người mua vé.");return;}
        if(method.getSelectedItem()==null){owner.message("Chọn phương thức thanh toán.");return;}
        String payment=method.getSelectedItem().toString(),signature=number+"|"+payment;
        if(!signature.equals(lastInput)){requestKey=UUID.randomUUID().toString();lastInput=signature;}
        var request=Map.<String,Object>of("phone",number,"payment_method",payment,"request_key",requestKey);
        owner.run(()->service.action("/day-passes",request),order->new PaymentCheckout(owner,service,order,()->{
            requestKey=UUID.randomUUID().toString();lastInput="";phone.setText("");owner.updated();reload();
        }).open(),sell);
    }
}
