package vn.gymapp.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.request.payment.PaymentRequest;
import vn.gymapp.backend.controller.dto.response.payment.PaymentResponse;
import vn.gymapp.backend.controller.security.CurrentSession;
import vn.gymapp.backend.model.enums.PaymentIntent;
import vn.gymapp.backend.service.payment.PaymentService;

@RestController
@RequestMapping("/api")
public class MembershipController {
    private final CurrentSession currentSession;
    private final PaymentService payments;

    public MembershipController(CurrentSession currentSession, PaymentService payments) {
        this.currentSession = currentSession;
        this.payments = payments;
    }

    @PostMapping("/memberships")
    public PaymentResponse membership(@RequestBody PaymentRequest form, HttpServletRequest request) {
        return PaymentResponse.from(payments.create(currentSession.current(request), form.renewedFromId()==null?PaymentIntent.PURCHASE:PaymentIntent.RENEW, form.toCommand()));
    }

    @PostMapping("/memberships/upgrade")
    public PaymentResponse upgrade(@RequestBody PaymentRequest form, HttpServletRequest request) {
        return PaymentResponse.from(payments.create(currentSession.current(request),PaymentIntent.UPGRADE, form.toCommand()));
    }
}
