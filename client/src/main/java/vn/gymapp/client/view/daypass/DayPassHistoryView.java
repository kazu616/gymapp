package vn.gymapp.client.view.daypass;

import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.view.Window;
import vn.gymapp.client.view.common.BaseTableView;

public final class DayPassHistoryView extends BaseTableView {
    public DayPassHistoryView(Window window, CatalogService catalogService, String title) {
        super(window, catalogService, "day-pass", title, List.of());

    }
}
