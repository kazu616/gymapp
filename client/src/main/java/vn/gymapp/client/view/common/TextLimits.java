package vn.gymapp.client.view.common;

import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.*;

public final class TextLimits {
    private static final Set<String> AREAS = Set.of("note", "description", "address", "billing_address", "revocation_note", "void_reason");

    private TextLimits() {}

    static boolean multiline(String key) { return AREAS.contains(key); }

    static boolean isCode(String key) {
        return key.equals("code") || key.equals("asset_code") || key.equals("tax_code");
    }

    private static String normalizeCode(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd').replace('Đ', 'D')
                .replaceAll("(?U)\\s", "_");
    }

    static int maximum(String key) {
        if (multiline(key)) return 500;
        if (key.equals("code") || key.endsWith("_code") || key.equals("license_uuid")
                || key.equals("coach_staff_id") || key.equals("nfc_uid")) return 100;
        return switch (key) {
            case "cccd" -> 12;
            case "password" -> 72;
            case "phone", "phone_e164", "representative_phone" -> 20;
            case "bank_account_no" -> 34;
            default -> 200;
        };
    }

    public static void attach(JTextField input, String key) {
        Counter counter = new Counter(input, key);
        // Keep the document limit without displaying password length or reserving space for it.
        if (input instanceof JPasswordField || key.equals("password")) return;
        input.setBorder(BorderFactory.createCompoundBorder(input.getBorder(), counter));
    }

    static JComponent area(JTextArea input, String key) {
        input.setLineWrap(true);
        input.setWrapStyleWord(true);
        JScrollPane scroll = Theme.scroll(input);
        scroll.setPreferredSize(new Dimension(300, 90));
        JPanel group = Theme.panel(new BorderLayout());
        group.add(scroll, BorderLayout.CENTER);
        JLabel count = Theme.label("", 12, Font.PLAIN, Theme.MUTED);
        count.setBorder(new Counter(input, key, count));
        count.setPreferredSize(new Dimension(90, 20));
        group.add(count, BorderLayout.SOUTH);
        return group;
    }

    private static final class Counter extends EmptyBorder implements DocumentListener {
        private final JTextComponent input;
        private final JComponent display;
        private final int maximum;
        private final boolean bytes;
        private int used;

        Counter(JTextComponent input, String key) {
            this(input, key, input);
        }

        Counter(JTextComponent input, String key, JComponent display) {
            super(0, 0, 0, 60);
            this.input = input;
            this.display = display;
            maximum = maximum(key);
            bytes = key.equals("password");
            AbstractDocument document = (AbstractDocument) input.getDocument();
            document.setDocumentFilter(new DocumentFilter() {
                @Override public void insertString(FilterBypass bypass, int offset, String text, AttributeSet attributes)
                        throws BadLocationException {
                    replace(bypass, offset, 0, text, attributes);
                }

                @Override public void replace(FilterBypass bypass, int offset, int length, String text, AttributeSet attributes)
                        throws BadLocationException {
                    if (isCode(key) && text != null) text = normalizeCode(text);
                    if (key.equals("cccd") && text != null && !text.matches("[0-9]*")) {
                        Toolkit.getDefaultToolkit().beep();
                        return;
                    }
                    int total = used - size(document.getText(offset, length)) + size(text);
                    if (total <= maximum || total < used) bypass.replace(offset, length, text, attributes);
                    else Toolkit.getDefaultToolkit().beep();
                }
            });
            document.addDocumentListener(this);
            update();
        }

        private int size(String value) {
            if (value == null) return 0;
            return bytes ? value.getBytes(StandardCharsets.UTF_8).length : value.codePointCount(0, value.length());
        }

        private void update() {
            try {
                Document document = input.getDocument();
                used = size(document.getText(0, document.getLength()));
                display.repaint();
            } catch (BadLocationException error) {
                throw new IllegalStateException(error);
            }
        }

        @Override public void insertUpdate(DocumentEvent event) { update(); }
        @Override public void removeUpdate(DocumentEvent event) { update(); }
        @Override public void changedUpdate(DocumentEvent event) { update(); }

        @Override public void paintBorder(Component component, Graphics graphics, int x, int y, int width, int height) {
            Graphics copy = graphics.create();
            copy.setFont(Theme.font(11, Font.PLAIN));
            copy.setColor(used >= maximum ? Theme.RED : Theme.MUTED);
            String label = used + "/" + maximum;
            FontMetrics metrics = copy.getFontMetrics();
            copy.drawString(label, x + width - metrics.stringWidth(label) - 2,
                    y + (height - metrics.getHeight()) / 2 + metrics.getAscent());
            copy.dispose();
        }
    }
}
