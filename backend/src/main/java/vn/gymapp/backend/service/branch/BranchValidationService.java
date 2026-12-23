package vn.gymapp.backend.service.branch;

import java.util.*;
import org.springframework.stereotype.Service;
import static vn.gymapp.backend.util.CatalogValidationUtil.*;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.enums.PaymentMethod;
import vn.gymapp.backend.service.payment.BankQrService;

@Service
public class BranchValidationService {
    private final BankQrService bankQr;

    BranchValidationService(
            BankQrService bankQr) {
        this.bankQr = bankQr;
    }

    public void validateTenant(Map<String, Object> merged) {
        requiredFields(merged, "code", "legal_name", "representative_name", "representative_phone");
    }

    public void validateBranch(Map<String, Object> merged, Map<String, Object> changes) {
        requiredFields(merged,"tenant_id","code","name","opened_on","opens_at","closes_at","payment_methods");
        if(!time(merged.get("opens_at")).isBefore(time(merged.get("closes_at"))))
            throw Problem.invalid("Giờ mở phải trước giờ đóng.");
        options(required(merged,"payment_methods"),Set.of(PaymentMethod.CASH.name(),PaymentMethod.TRANSFER.name(),PaymentMethod.CARD.name()),false);
        if(changes.keySet().stream().anyMatch(Set.of("bank_name","bank_account_no","bank_account_holder")::contains)
                && List.of("bank_name","bank_account_no","bank_account_holder").stream().anyMatch(field->text(merged,field)!=null)) {
            Map<String, Object> recipient = bankQr.recipient(merged);
            changes.put("bank_name",recipient.get("bank_name"));
            changes.put("bank_account_no",recipient.get("bank_account_no"));
            changes.put("bank_account_holder",recipient.get("bank_account_holder"));
        }
    }

    public void validateCost(Map<String, Object> merged) {
        requiredFields(merged, "period_month", "electricity_kwh", "electricity_rate_vnd",
                "water_m3", "water_rate_vnd", "payroll_vnd");
    }
}
