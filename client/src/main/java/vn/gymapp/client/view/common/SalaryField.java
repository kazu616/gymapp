package vn.gymapp.client.view.common;

import java.math.BigDecimal;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

final class SalaryField extends JTextField {
    static boolean supports(String field) {
        return field.equals("monthly_salary_vnd") || field.equals("payroll_vnd");
    }

    SalaryField(String initial) {
        super(24);
        ((AbstractDocument) getDocument()).setDocumentFilter(new SalaryFilter());
        setText(initial);
    }

    String amount() {
        return getText().replace(".", "");
    }

    private final class SalaryFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass bypass, int offset, String text, AttributeSet attributes)
                throws BadLocationException {
            replace(bypass, offset, 0, text, attributes);
        }

        @Override
        public void remove(FilterBypass bypass, int offset, int length) throws BadLocationException {
            replace(bypass, offset, length, "", null);
        }

        @Override
        public void replace(FilterBypass bypass, int offset, int length, String text, AttributeSet attributes)
                throws BadLocationException {
            String current = getText();
            String input = text == null ? "" : text.strip();
            if (!input.matches("[0-9]*|[0-9]{1,3}([.][0-9]{3})+|[0-9]{1,3}(,[0-9]{3})+")) return;
            input = input.replace(",", "");
            // Backspace and Delete skip a grouping separator and remove the adjacent digit.
            if (length == 1 && input.isEmpty() && current.charAt(offset) == '.' && getSelectedText() == null) {
                if (getCaretPosition() > offset) offset--;
                length++;
            }
            String suffix = current.substring(offset + length).replace(".", "");
            String digits = (current.substring(0, offset) + input).replace(".", "") + suffix;
            if (digits.length() > 15) return;
            String formatted = digits.isEmpty() ? "" : Vietnamese.number(new BigDecimal(digits), 0);
            bypass.replace(0, current.length(), formatted, attributes);
            int caret = formatted.length();
            for (int remaining = suffix.length(); remaining > 0 && caret > 0; ) {
                if (formatted.charAt(--caret) != '.') remaining--;
            }
            setCaretPosition(caret);
        }
    }
}
