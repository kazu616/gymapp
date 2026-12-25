package vn.gymapp.client.view;

import java.awt.*;
import java.util.*;
import javax.swing.*;
import vn.gymapp.client.service.account.AuthService;
import vn.gymapp.client.view.common.Theme;
import vn.gymapp.client.view.common.TextLimits;

final class LoginView extends JPanel {
    private final Window window;
    private final AuthService authentication;
    private final JTextField username = Theme.input(new JTextField(24));
    private final JPasswordField password = Theme.input(new JPasswordField(24));
    private final JButton enter = Theme.button("Đăng nhập", true);

    LoginView(Window window, AuthService authentication) {
        super(new GridLayout(1, 2));
        this.window = window;
        this.authentication = authentication;
        TextLimits.attach(username, "username");
        TextLimits.attach(password, "password");
        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(Theme.NAV);
        JPanel intro = Theme.panel(new GridLayout(0,1,0,12));
        intro.add(Theme.label("GymApp",48,Font.BOLD,Theme.WHITE));
        intro.add(Theme.label("Quản lý phòng tập và hội viên",20,Font.PLAIN,Theme.NAV_TEXT));
        brand.add(intro);
        add(brand);
        JPanel area = new JPanel(new GridBagLayout());
        JPanel form = Theme.card(new BorderLayout(0,24));
        JPanel title = Theme.panel(new GridLayout(0,1,0,5));
        title.add(Theme.label("Đăng nhập",32,Font.BOLD,Theme.INK));
        title.add(Theme.label("Nhập tài khoản được cấp để vào hệ thống.",14,Font.PLAIN,Theme.MUTED));
        form.add(title,BorderLayout.NORTH);
        JPanel fields = Theme.panel(new GridLayout(0,1,0,8));
        fields.add(new JLabel(Theme.required("Tên đăng nhập")));
        fields.add(username);
        fields.add(new JLabel(Theme.required("Mật khẩu")));
        fields.add(password);
        form.add(fields,BorderLayout.CENTER);
        form.add(enter,BorderLayout.SOUTH);
        area.add(form);
        add(area);
        enter.addActionListener(event -> submit());
    }

    void prepareForInput() {
        getRootPane().setDefaultButton(enter);
        SwingUtilities.invokeLater(username::requestFocusInWindow);
    }

    private void submit() {
        if (!enter.isEnabled()) return;
        String login = username.getText().strip();
        char[] characters = password.getPassword();
        String secret = new String(characters);
        Arrays.fill(characters, '\0');
        if (login.isBlank() || secret.isBlank()) {
            window.message("Nhập tên đăng nhập và mật khẩu.");
            return;
        }
        window.run(() -> authentication.login(login, secret), user -> {
            password.setText("");
            window.showDashboard(user);
        }, enter);
    }
}
