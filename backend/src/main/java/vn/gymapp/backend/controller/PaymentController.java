package vn.gymapp.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.response.payment.BankResponse;
import vn.gymapp.backend.controller.dto.response.payment.PaymentResponse;
import vn.gymapp.backend.controller.security.CurrentSession;
import vn.gymapp.backend.service.payment.BankQrService;
import vn.gymapp.backend.service.payment.PaymentService;

@RestController
@RequestMapping("/api")
public class PaymentController {
    private final CurrentSession currentSession;
    private final PaymentService payments;
    private final BankQrService bankQr;

    public PaymentController(CurrentSession currentSession, PaymentService payments, BankQrService bankQr) {
        this.currentSession = currentSession;
        this.payments = payments;
        this.bankQr = bankQr;
    }

    @GetMapping("/payments")
    public List<PaymentResponse> payments(HttpServletRequest request) {
        return payments.recent(currentSession.current(request)).stream()
                .map(PaymentResponse::from).toList();
    }

    @GetMapping("/payments/{id}")
    public PaymentResponse payment(@PathVariable long id, HttpServletRequest request) {
        return PaymentResponse.from(payments.get(currentSession.current(request), id));
    }

    @PostMapping({"/payments/{id}/confirm","/payments/{id}/confirm-cash"})
    public PaymentResponse cash(@PathVariable long id, HttpServletRequest request) {
        return PaymentResponse.from(payments.confirm(currentSession.current(request), id));
    }

    @PostMapping("/payments/{id}/cancel")
    public PaymentResponse cancelPayment(@PathVariable long id, HttpServletRequest request) {
        return PaymentResponse.from(payments.cancel(currentSession.current(request), id));
    }

    @GetMapping("/banks")
    public List<BankResponse> banks(HttpServletRequest request) {
        currentSession.current(request);
        return bankQr.banks().stream().map(BankResponse::from).toList();
    }
}
