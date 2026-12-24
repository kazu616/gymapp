package vn.gymapp.client.view.platform;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.model.SessionUser;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class TenantView extends BaseTableView {
    private static List<String> inputFields(SessionUser user) {
        if (user.platform()) {
            return List.of("code", "legal_name", "tax_code", "billing_address",
                "representative_name", "representative_phone", "representative_email", "is_active");
        }
        return List.of("legal_name", "tax_code", "billing_address", "representative_name",
                "representative_phone", "representative_email");
    }

    public TenantView(Window window, CatalogService catalogService, String title) {
        super(window, catalogService, "tenant", title, inputFields(window.user()));
        if (window.user().platform()) addCreateButton();
        addEditButton();
        if (window.user().platform()) addRemoveButton("Ngừng / xóa");
    }
}
