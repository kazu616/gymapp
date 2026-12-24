package vn.gymapp.client.view.attendance;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class AttendanceHistoryView extends BaseTableView {
    public AttendanceHistoryView(Window window, CatalogService catalogService, String title) {
        super(window, catalogService, "attendance", title, List.of());

    }
}
