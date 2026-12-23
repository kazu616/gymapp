package vn.gymapp.client;

import javax.swing.*;
import vn.gymapp.client.data.ApiClient;
import vn.gymapp.client.data.GymApi;
import vn.gymapp.client.service.ClientServices;
import vn.gymapp.client.service.impl.*;
import vn.gymapp.client.view.Window;

public final class Desktop {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new Window(createServices()).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,e.getMessage(),"GymApp",JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static ClientServices createServices() {
        ApiClient apiClient = new ApiClient();
        GymApi gymApi = new GymApi(apiClient);
        CatalogServiceImpl catalog = new CatalogServiceImpl(gymApi);
        return new ClientServices(
                new AuthServiceImpl(gymApi),
                catalog,
                new MemberServiceImpl(gymApi, catalog),
                new DayPassServiceImpl(gymApi),
                new PaymentServiceImpl(gymApi),
                new AttendanceServiceImpl(gymApi),
                new ReportServiceImpl(gymApi),
                new PlatformServiceImpl(gymApi));
    }
}
