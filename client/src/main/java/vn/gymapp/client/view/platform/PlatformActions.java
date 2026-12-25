package vn.gymapp.client.view.platform;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JOptionPane;
import vn.gymapp.client.model.dto.request.platform.CreateAccountRequest;
import vn.gymapp.client.model.dto.request.platform.IssueLicenseRequest;
import vn.gymapp.client.model.dto.request.platform.RevokeLicenseRequest;
import vn.gymapp.client.service.platform.PlatformService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.Vietnamese;

final class PlatformActions {
    private final Window window;
    private final PlatformService platform;

    PlatformActions(Window window, PlatformService platform) {
        this.window = window;
        this.platform = platform;
    }

    void createOwner(JsonNode target) {
        String id = target.path("id").asText();
        window.forms().open("Tạo tài khoản chủ đại lý · " + target.path("code").asText(), "tenant-owner",
                List.of("full_name", "username", "password"), null, fields -> {
                    CreateAccountRequest request = new CreateAccountRequest((String) fields.get("full_name"),
                            (String) fields.get("username"), (String) fields.get("password"));
                    return platform.createOwner(id, request);
                }, window::updated);
    }

    void issue(JsonNode branch, Runnable showHistory) {
        window.forms().open("Cấp giấy phép · " + branch.path("code").asText(), "license",
                List.of("starts_at", "expires_at", "amount_vnd", "payment_method"), null, fields -> {
                    String amount = (String) fields.get("amount_vnd");
                    return platform.issueLicense(branch.path("id").asText(), new IssueLicenseRequest(
                            (String) fields.get("starts_at"), (String) fields.get("expires_at"),
                            amount == null ? null : new BigDecimal(amount), (String) fields.get("payment_method")));
                }, () -> { window.updated(); showHistory.run(); });
    }

    boolean active(JsonNode license) {
        return "ACTIVE".equals(license.path("license_status").asText());
    }

    void details(JsonNode license, LicenseHistoryView history) {
        StringBuilder text = new StringBuilder();
        for (String key : List.of("branch_name", "license_uuid", "license_status", "starts_at", "expires_at",
                "amount_vnd", "payment_method", "issued_at", "revoked_at", "revocation_note")) {
            if (license.hasNonNull(key)) text.append(Vietnamese.label(key)).append("    ")
                    .append(Vietnamese.format(key, license.path(key))).append("\n");
        }
        Object[] choices = active(license) ? new Object[]{"Đóng", "Thu hồi giấy phép"} : new Object[]{"Đóng"};
        javax.swing.JTextArea info = new javax.swing.JTextArea(text.toString(), 13, 46);
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setCaretPosition(0);
        int option = JOptionPane.showOptionDialog(window, new javax.swing.JScrollPane(info), "Chi tiết giấy phép",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
        if (option == 1) revoke(license, history);
    }

    void revoke(JsonNode license, LicenseHistoryView history) {
        if (!active(license)) return;
        String uuid = license.path("license_uuid").asText();
        window.forms().open("Thu hồi giấy phép · " + license.path("branch_name").asText() + " · " + uuid,
                "license", List.of("note"), null, fields -> {
            platform.revokeLicense(license.path("id").asText(), new RevokeLicenseRequest((String) fields.get("note")));
            return null;
        }, () -> { window.updated(); history.onOpen(); });
    }
}
