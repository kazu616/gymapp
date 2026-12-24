package vn.gymapp.client.view;

import java.awt.*;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import vn.gymapp.client.config.ClientServices;
import vn.gymapp.client.model.SessionUser;
import vn.gymapp.client.view.common.FormDialog;
import vn.gymapp.client.view.common.Theme;

public final class Window extends JFrame {
    private final ClientServices services;
    private final BackgroundTasks tasks = new BackgroundTasks(this);
    private final FormDialog forms;
    private long screenVersion;
    private DashboardView dashboard;

    public Window(ClientServices services) throws Exception {
        super("GymApp");
        Theme.install();
        this.services = services;
        this.forms = new FormDialog(this, services.payment(), services.catalog());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(940,620));
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1440,screen.width),Math.min(920,screen.height));
        setLocationRelativeTo(null);
        showLogin();
    }

    public SessionUser user() { return services.auth().currentUser(); }

    long screenVersion() { return screenVersion; }

    void showLogin() {
        screenVersion++;
        if (user() != null) services.auth().clearSession();
        dashboard = null;
        LoginView login = new LoginView(this, services.auth());
        showScreen(login);
        login.prepareForInput();
    }

    void showDashboard(SessionUser selectedUser) {
        screenVersion++;
        getRootPane().setDefaultButton(null);
        dashboard = new DashboardView(this, services, selectedUser);
        showScreen(dashboard);
        dashboard.openFirst();
    }

    private void showScreen(JPanel screen) {
        setContentPane(screen);
        revalidate();
        repaint();
    }

    public void updated() {
        if (dashboard != null) {
            dashboard.invalidateData();
        }
    }

    public FormDialog forms() {
        return forms;
    }

    public void message(String text) {
        JOptionPane.showMessageDialog(tasks.activeWindow(), text, "GymApp", JOptionPane.INFORMATION_MESSAGE);
    }

    public <Result> void run(Callable<Result> work, Consumer<Result> success, JComponent... controls) {
        tasks.run(work, success, controls);
    }
}
