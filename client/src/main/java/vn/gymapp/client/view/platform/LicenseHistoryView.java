package vn.gymapp.client.view.platform;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class LicenseHistoryView extends BaseTableView {
    public LicenseHistoryView(Window window, CatalogService catalogService, String title) {
        super(window, catalogService, "license", title, List.of());
    }

    @Override
    protected void configureColumns(List<String> columns) {
        if (columns.remove("branch_name")) columns.add(1, "branch_name");
    }
}
