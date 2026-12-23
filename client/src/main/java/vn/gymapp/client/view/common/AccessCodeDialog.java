package vn.gymapp.client.view.common;

import java.awt.*;
import javax.swing.*;
import vn.gymapp.client.service.QrCodeImages;
import vn.gymapp.client.view.Window;

public final class AccessCodeDialog {
    public static void show(Window owner,String title,String code,String description) {
        JDialog dialog = new JDialog(owner,title,true);JPanel card = Theme.card(new BorderLayout(0,12));
        JPanel heading = Theme.panel(new GridLayout(0,1,0,6));
        heading.add(Theme.label(title,22,Font.BOLD,Theme.INK));heading.add(Theme.label(description,13,Font.PLAIN,Theme.MUTED));
        card.add(heading,BorderLayout.NORTH);
        JPanel center = Theme.panel(new BorderLayout(0,8));
        center.add(new JLabel(new ImageIcon(QrCodeImages.image(code,280))),BorderLayout.CENTER);
        JLabel value = Theme.label(code,26,Font.BOLD,Theme.BRAND);value.setHorizontalAlignment(SwingConstants.CENTER);center.add(value,BorderLayout.SOUTH);
        card.add(center,BorderLayout.CENTER);
        JPanel footer = Theme.panel(new BorderLayout(0,12));
        JTextArea note = new JTextArea("Dùng đúng mã này cho NFC, quét QR hoặc nhập mã tại cửa. Mỗi vé ngày có một lượt vào và một lượt ra.");
        note.setFont(Theme.font(13,Font.PLAIN));note.setForeground(Theme.MUTED);note.setLineWrap(true);note.setWrapStyleWord(true);note.setEditable(false);note.setOpaque(false);note.setRows(2);
        footer.add(note,BorderLayout.NORTH);
        JPanel actions = Theme.panel(new FlowLayout(FlowLayout.RIGHT,8,0));
        JButton copy = Theme.button("Sao chép mã",false);copy.addActionListener(e->Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection(code),null));
        JButton close = Theme.button("Đóng",true);close.addActionListener(e->dialog.dispose());actions.add(copy);actions.add(close);
        footer.add(actions,BorderLayout.SOUTH);card.add(footer,BorderLayout.SOUTH);dialog.setContentPane(card);
        dialog.setSize(520,580);dialog.setLocationRelativeTo(owner);dialog.setVisible(true);
    }
}
