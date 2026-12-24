package vn.gymapp.client.view.service;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class ServiceView extends BaseTableView {
    public ServiceView(Window window, CatalogService catalogService, String title) {
        super(window, catalogService, "service", title, List.of("code", "name", "description", "is_active"));
        addCreateButton();
        addEditButton();
        addRemoveButton("Ngừng / xóa");
    }
}
