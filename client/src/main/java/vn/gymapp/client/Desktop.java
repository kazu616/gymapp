package vn.gymapp.client;

import javax.swing.*;
import vn.gymapp.client.data.ApiClient;
import vn.gymapp.client.service.GymService;
import vn.gymapp.client.view.Window;

public final class Desktop {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new Window(new GymService(new ApiClient())).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,e.getMessage(),"GymApp",JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
