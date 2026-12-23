package vn.gymapp.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.request.payment.PaymentRequest;
import vn.gymapp.backend.controller.dto.response.payment.DayOfferResponse;
import vn.gymapp.backend.controller.dto.response.payment.PaymentResponse;
import vn.gymapp.backend.controller.security.CurrentSession;
import vn.gymapp.backend.model.enums.PaymentIntent;
import vn.gymapp.backend.service.payment.PaymentService;
import vn.gymapp.backend.service.plan.PlanSaleService;

@RestController
@RequestMapping("/api")
public class DayPassController {
    private final CurrentSession currentSession;
    private final PaymentService payments;
    private final PlanSaleService planSales;

    public DayPassController(CurrentSession currentSession, PaymentService payments, PlanSaleService planSales) {
        this.currentSession = currentSession;
        this.payments = payments;
        this.planSales = planSales;
    }

    @PostMapping("/day-passes")
    public PaymentResponse dayPass(@RequestBody PaymentRequest form, HttpServletRequest request) {
        return PaymentResponse.from(payments.create(currentSession.current(request),PaymentIntent.DAY_PASS, form.toCommand()));
    }

    @GetMapping("/day-passes/offer")
    public DayOfferResponse dayOffer(HttpServletRequest request) {
        return DayOfferResponse.from(planSales.dayOffer(currentSession.current(request)));
    }
}
