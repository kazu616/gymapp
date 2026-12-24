package vn.gymapp.client.view;

import java.awt.*;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import vn.gymapp.client.exception.ApiError;
import vn.gymapp.client.model.SessionUser;
import vn.gymapp.client.view.common.Vietnamese;

final class BackgroundTasks {
    private final Window window;

    BackgroundTasks(Window window) {
        this.window = window;
    }

    Component activeWindow() {
        java.awt.Window active = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        return active == null ? window : active;
    }

    <Result> void run(Callable<Result> work, Consumer<Result> success, JComponent... controls) {
        for (JComponent control : controls) control.setEnabled(false);
        long originalScreen = window.screenVersion();
        SessionUser originalUser = window.user();
        new SwingWorker<Result, Void>() {
            @Override
            protected Result doInBackground() throws Exception {
                return work.call();
            }

            @Override
            protected void done() {
                for (JComponent control : controls) control.setEnabled(true);
                // Login and branch selection update SessionContext before this callback.
                if (originalScreen != window.screenVersion()) return;
                try {
                    success.accept(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException exception) {
                    showFailure(exception.getCause(), originalUser);
                }
            }
        }.execute();
    }

    private void showFailure(Throwable cause, SessionUser originalUser) {
        if (cause instanceof ApiError error && error.status == 401 && originalUser != null) {
            if (activeWindow() instanceof JDialog dialog && dialog.getOwner() == window) {
                dialog.dispose();
            }
            window.showLogin();
        }
        String message = Objects.toString(cause.getMessage(), "Không thực hiện được yêu cầu.");
        JOptionPane.showMessageDialog(activeWindow(), Vietnamese.message(message), "GymApp", JOptionPane.ERROR_MESSAGE);
    }
}
