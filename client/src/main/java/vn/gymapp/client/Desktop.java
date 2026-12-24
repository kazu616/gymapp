package vn.gymapp.client;

import javax.swing.*;
import vn.gymapp.client.config.ClientServices;
import vn.gymapp.client.repository.AttendanceRepository;
import vn.gymapp.client.repository.AuthRepository;
import vn.gymapp.client.repository.CatalogRepository;
import vn.gymapp.client.repository.DayPassRepository;
import vn.gymapp.client.repository.MemberRepository;
import vn.gymapp.client.repository.PaymentRepository;
import vn.gymapp.client.repository.PlatformRepository;
import vn.gymapp.client.repository.ReportRepository;
import vn.gymapp.client.repository.http.ApiClient;
import vn.gymapp.client.service.account.AuthServiceImpl;
import vn.gymapp.client.service.attendance.AttendanceServiceImpl;
import vn.gymapp.client.service.catalog.CatalogServiceImpl;
import vn.gymapp.client.service.membership.MemberServiceImpl;
import vn.gymapp.client.service.payment.PaymentServiceImpl;
import vn.gymapp.client.service.plan.DayPassServiceImpl;
import vn.gymapp.client.service.platform.PlatformServiceImpl;
import vn.gymapp.client.service.report.ReportServiceImpl;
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
        CatalogServiceImpl catalog = new CatalogServiceImpl(new CatalogRepository(apiClient));
        return new ClientServices(
                new AuthServiceImpl(new AuthRepository(apiClient)),
                catalog,
                new MemberServiceImpl(new MemberRepository(apiClient), catalog),
                new DayPassServiceImpl(new DayPassRepository(apiClient)),
                new PaymentServiceImpl(new PaymentRepository(apiClient)),
                new AttendanceServiceImpl(new AttendanceRepository(apiClient)),
                new ReportServiceImpl(new ReportRepository(apiClient)),
                new PlatformServiceImpl(new PlatformRepository(apiClient)));
    }
}
