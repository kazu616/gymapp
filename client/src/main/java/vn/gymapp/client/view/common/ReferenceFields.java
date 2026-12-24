package vn.gymapp.client.view.common;

import com.fasterxml.jackson.databind.JsonNode;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.swing.*;
import vn.gymapp.client.service.catalog.CatalogService;

final class ReferenceFields {
    private ReferenceFields() {}

    private record Source(String resource, String code, String name) {}
    private record Choice(String id, String label) {
        @Override public String toString() { return label; }
    }

    private static final Map<String,Source> SOURCES = Map.of(
            "tenant_id", new Source("tenant", "code", "legal_name"),
            "branch_id", new Source("branch", "code", "name"),
            "license_id", new Source("license", "license_uuid", "branch_name"),
            "equipment_id", new Source("equipment", "asset_code", "name"),
            "coach_staff_id", new Source("staff", "access_code", "full_name"),
            "service_ids", new Source("service", "code", "name"));

    static boolean supports(String field) { return SOURCES.containsKey(field); }

    static Map<String,List<JsonNode>> load(CatalogService catalog, List<String> fields, boolean manager)
            throws IOException {
        Map<String,List<JsonNode>> result = new HashMap<>();
        for (String field : fields) {
            if (!supports(field) || (field.equals("coach_staff_id") && !manager)) continue;
            result.put(field, catalog.all(SOURCES.get(field).resource()));
        }
        return result;
    }

    static JComponent editor(String field, String initial, List<JsonNode> rows,
                             Map<String,Supplier<String>> values) {
        boolean coach = field.equals("coach_staff_id");
        if (coach && rows == null) {
            // Receptionists can assign a PT without reading the staff directory.
            JTextField code = Theme.input(new JTextField(24));
            code.setText(initial.isBlank() ? "" : "NV" + initial);
            values.put(field, () -> code.getText().strip().replaceFirst("(?i)^NV", ""));
            return code;
        }
        Source source = SOURCES.get(field);
        List<Choice> choices = new ArrayList<>();
        for (JsonNode row : rows) {
            if (coach && !row.path("role").asText().equals("PT")) continue;
            if (field.equals("license_id") && row.hasNonNull("revoked_at")) continue;
            String label = row.path(source.code()).asText("") + " · " + row.path(source.name()).asText("");
            choices.add(new Choice(row.path("id").asText(), label));
        }
        if (field.equals("service_ids")) return services(initial, choices, values);
        JComboBox<Choice> combo = Theme.input(new JComboBox<>());
        combo.addItem(new Choice("", coach ? "Chưa phân công" : "Chọn…"));
        for (Choice choice : choices) {
            combo.addItem(choice);
            if (choice.id().equals(initial)) combo.setSelectedItem(choice);
        }
        if (!initial.isBlank() && combo.getSelectedIndex() == 0) {
            Choice previous = new Choice(initial, "Giữ lựa chọn hiện tại");
            combo.addItem(previous);
            combo.setSelectedItem(previous);
        }
        values.put(field, () -> ((Choice) combo.getSelectedItem()).id());
        return combo;
    }

    private static JComponent services(String initial, List<Choice> choices, Map<String,Supplier<String>> values) {
        Set<String> selected = new HashSet<>(Arrays.asList(initial.split("\\s*,\\s*")));
        JPanel panel = Theme.panel(new GridLayout(0, 1));
        Map<String,JCheckBox> boxes = new LinkedHashMap<>();
        for (Choice choice : choices) {
            JCheckBox box = new JCheckBox(choice.label(), selected.contains(choice.id()));
            box.setOpaque(false);
            boxes.put(choice.id(), box);
            panel.add(box);
        }
        values.put("service_ids", () -> boxes.entrySet().stream().filter(entry -> entry.getValue().isSelected())
                .map(Map.Entry::getKey).collect(Collectors.joining(",")));
        JScrollPane scroll = Theme.scroll(panel);
        scroll.setPreferredSize(new Dimension(280, 115));
        return scroll;
    }
}
