package vn.gymapp.client.view.platform;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.model.dto.request.platform.CreateAccountRequest;
import vn.gymapp.client.model.dto.request.platform.IssueLicenseRequest;
import vn.gymapp.client.model.dto.request.platform.RevokeLicenseRequest;
import vn.gymapp.client.service.platform.PlatformService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.FormDialog;
import vn.gymapp.client.view.common.Theme;

public final class PlatformActionsView extends JPanel {
    private final Window window;

    public PlatformActionsView(Window window, PlatformService platformService) {
        this.window = window;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        addAction("Tạo chủ đại lý","tenant_id full_name username password",fields->{
            String tenant=pathId(fields.remove("tenant_id"));
            return platformService.createOwner(tenant, new CreateAccountRequest(
                    (String) fields.get("full_name"), (String) fields.get("username"), (String) fields.get("password")));
        });
        addAction("Tạo quản lý chi nhánh","branch_id full_name username password",fields->{
            String branch=pathId(fields.remove("branch_id"));
            return platformService.createManager(branch, new CreateAccountRequest(
                    (String) fields.get("full_name"), (String) fields.get("username"), (String) fields.get("password")));
        });
        addAction("Cấp giấy phép","branch_id starts_at expires_at amount_vnd payment_method",fields->{
            String branch=pathId(fields.remove("branch_id"));
            return platformService.issueLicense(branch, new IssueLicenseRequest(
                    (String) fields.get("starts_at"), (String) fields.get("expires_at"),
                    fields.get("amount_vnd") == null ? null : new java.math.BigDecimal(fields.get("amount_vnd").toString()),
                    (String) fields.get("payment_method")));
        });
        addAction("Thu hồi giấy phép","license_id note",fields->{
            String license=pathId(fields.remove("license_id"));
            platformService.revokeLicense(license, new RevokeLicenseRequest((String) fields.get("note")));
            return null;
        });
    }

    private void addAction(String label,String inputs,FormDialog.Command command) {
        JButton button = Theme.button(label,getComponentCount()==0);
        JPanel row = Theme.card(new BorderLayout());
        row.add(button,BorderLayout.WEST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE,68));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(e->window.forms().open(label,"",List.of(inputs.split(" ")),null,command,window::updated));
        add(row);
        add(Box.createVerticalStrut(8));
    }

    private String pathId(Object id) {
        if(id==null || !id.toString().matches("[1-9][0-9]*")) throw new IllegalArgumentException("Cần một mã số dương.");
        return id.toString();
    }

}
