package vn.gymapp.client.view.common;

import java.awt.Component;
import java.awt.Container;
import java.time.DateTimeException;
import java.util.*;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

final class RequiredFields {
    private static final Set<String> BANK = Set.of("bank_name", "bank_account_no", "bank_account_holder");
    private static final Set<String> ACCOUNT = Set.of("full_name", "username", "password");
    private static final Map<String,Set<String>> REQUIRED = Map.ofEntries(
            Map.entry("tenant", Set.of("code", "legal_name", "representative_name", "representative_phone")),
            Map.entry("branch", Set.of("code", "name", "opened_on", "opens_at", "closes_at", "payment_methods")),
            Map.entry("member", Set.of("full_name", "phone_e164")),
            Map.entry("staff", Set.of("full_name", "role")),
            Map.entry("service", Set.of("code", "name")),
            Map.entry("plan", Set.of("code", "name", "kind", "duration_value", "duration_unit",
                    "access_windows", "list_price_vnd", "service_ids")),
            Map.entry("equipment", Set.of("asset_code", "name", "status", "unit_price_vnd")),
            Map.entry("repair", Set.of("equipment_id", "started_at")),
            Map.entry("cost", Set.of("period_month", "electricity_kwh", "electricity_rate_vnd", "water_m3", "water_rate_vnd")),
            Map.entry("license", Set.of("expires_at", "amount_vnd", "payment_method")),
            Map.entry("branch-manager", ACCOUNT),
            Map.entry("tenant-owner", ACCOUNT));

    private final String resource;
    private final boolean editing;
    private final Map<String,Supplier<String>> fields;
    private final Map<String,JLabel> labels = new LinkedHashMap<>();

    RequiredFields(String resource, boolean editing, Map<String,Supplier<String>> fields) {
        this.resource = resource;
        this.editing = editing;
        this.fields = fields;
    }

    private boolean present(String key) {
        Supplier<String> read = fields.get(key);
        if (read == null) return false;
        try {
            return !read.get().isBlank();
        } catch (DateTimeException invalidDate) {
            return false;
        }
    }

    boolean required(String key) {
        if (REQUIRED.getOrDefault(resource, Set.of()).contains(key)) return true;
        return switch (resource) {
            case "branch" -> BANK.contains(key) && BANK.stream().anyMatch(this::present);
            case "repair" -> key.equals("cost_vnd") && present("finished_at");
            case "staff" -> (key.equals("username") && present("password"))
                    || (key.equals("password") && !editing && present("username"));
            case "cost" -> editing && (key.equals("payroll_vnd") || key.equals("other_operating_vnd"));
            default -> false;
        };
    }

    void register(String key, JLabel label, JComponent editor) {
        label.putClientProperty("caption", label.getText());
        labels.put(key, label);
        if (BANK.contains(key) || key.equals("finished_at") || key.equals("username") || key.equals("password"))
            listen(editor);
    }

    void refresh() {
        labels.forEach((key, label) -> {
            String caption = (String) label.getClientProperty("caption");
            label.setText(required(key) ? Theme.required(caption) : caption);
        });
    }

    private void listen(Component component) {
        if (component instanceof JComboBox<?> combo) {
            combo.addActionListener(event -> refresh());
        } else if (component instanceof JTextComponent text) {
            text.getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent event) { refresh(); }
                @Override public void removeUpdate(DocumentEvent event) { refresh(); }
                @Override public void changedUpdate(DocumentEvent event) { refresh(); }
            });
        } else if (component instanceof Container group) {
            for (Component child : group.getComponents()) listen(child);
        }
    }
}
