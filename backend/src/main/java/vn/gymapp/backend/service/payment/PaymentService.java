package vn.gymapp.backend.service.payment;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.model.enums.PaymentIntent;
import vn.gymapp.backend.model.enums.PaymentMethod;
import vn.gymapp.backend.model.enums.PaymentProvider;
import vn.gymapp.backend.model.enums.PaymentStatus;
import vn.gymapp.backend.model.enums.Resource;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.catalog.CatalogAccessService;
import vn.gymapp.backend.service.catalog.CatalogDataService;
import vn.gymapp.backend.service.dto.payment.BankQrData;
import vn.gymapp.backend.service.dto.payment.DayOffer;
import vn.gymapp.backend.service.dto.payment.NewPaymentOrder;
import vn.gymapp.backend.service.dto.payment.PaymentCommand;
import vn.gymapp.backend.service.dto.payment.PaymentOrderData;
import vn.gymapp.backend.service.dto.payment.PaymentQuote;
import vn.gymapp.backend.service.dto.payment.PaymentResult;
import vn.gymapp.backend.service.mapper.PaymentOrderMapper;
import vn.gymapp.backend.service.plan.PlanSaleService;

@Service
public class PaymentService {
    private final PaymentOrderService orders;
    private final CatalogDataService catalog;
    private final AccessService access;
    private final CatalogAccessService catalogAccess;
    private final PlanSaleService planSales;
    private final BankQrService bankQr;
    private final ObjectMapper mapper;
    private final long ttlMinutes;
    private final TransactionTemplate settlement;

    public PaymentService(
            PaymentOrderService orders,
            CatalogDataService catalog,
            AccessService access,
            CatalogAccessService catalogAccess,
            PlanSaleService planSales,
            BankQrService bankQr,
            ObjectMapper mapper,
            PlatformTransactionManager transactions,
            @Value("${GYM_PAYMENT_TTL_MINUTES:15}") long ttlMinutes) {
        this.orders = orders;
        this.catalog = catalog;
        this.access = access;
        this.catalogAccess = catalogAccess;
        this.planSales = planSales;
        this.bankQr = bankQr;
        this.mapper = mapper;
        this.ttlMinutes = ttlMinutes;
        settlement=new TransactionTemplate(transactions);
        settlement.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        settlement.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        if(ttlMinutes<1 || ttlMinutes>1440) throw new IllegalArgumentException("Thời hạn đơn cần từ 1 đến 1440 phút.");
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public PaymentResult create(SessionUser user,PaymentIntent intent,PaymentCommand input) {
        long branch=catalogAccess.lockOperations(user,true);
        String key=required(input.requestKey(), "request_key");
        try { key=UUID.fromString(key).toString(); }
        catch(IllegalArgumentException e) { throw Problem.invalid("Mã yêu cầu thanh toán không hợp lệ."); }
        LinkedHashMap<String, Object> form = new LinkedHashMap<String,Object>();
        form.put("payment_method",required(input.paymentMethod(), "payment_method"));
        if(!Set.of(PaymentMethod.CASH.name(),PaymentMethod.TRANSFER.name()).contains(form.get("payment_method"))) throw Problem.invalid("Chỉ hỗ trợ tiền mặt hoặc chuyển khoản QR.");
        if(intent == PaymentIntent.DAY_PASS) {
            form.put("phone",phone(required(input.phone(), "phone")));
        } else {
            form.put("plan_id",positiveId(input.planId(), "plan_id"));
            form.put("member_id",positiveId(input.memberId(), "member_id"));
            if(intent == PaymentIntent.RENEW) form.put("renewed_from_id",positiveId(input.renewedFromId(), "renewed_from_id"));
            if(intent == PaymentIntent.UPGRADE) form.put("upgraded_from_id",positiveId(input.upgradedFromId(), "upgraded_from_id"));
        }
        LocalDateTime now = access.now();
        orders.expire(branch,now);
        PaymentOrderData previous = orders.byRequest(key);
        if(previous!=null) {
            if(previous.branchId().longValue()!=branch || !sameRequest(previous,intent,form))
                throw Problem.conflict("Mã yêu cầu đã thuộc một giao dịch khác.");
            return view(previous);
        }
        Long member=form.get("member_id")==null?null:((Number)form.get("member_id")).longValue();
        PaymentOrderData pending = intent == PaymentIntent.DAY_PASS?orders.pendingDayPhone(branch,form.get("phone").toString(),now):orders.pendingForMember(branch, member, now);
        if(pending!=null) {
            if(!sameRequest(pending,intent,form))
                throw Problem.conflict("Khách đang có một đơn chờ thanh toán. Mở lại đơn đó hoặc hủy trước khi lập đơn khác.");
            return view(pending);
        }
        if(intent == PaymentIntent.DAY_PASS) {
            DayOffer offer = planSales.dayOffer(user);
            form.put("plan_id",offer.planId());form.put("visit_on",now.toLocalDate().toString());
            form.put("nfc_uid",planSales.allocateDayCode(branch));
        }
        PaymentQuote prepared = planSales.quote(user,intent,form);
        boolean cash=PaymentMethod.CASH.name().equals(form.get("payment_method"));
        Map<String,Object> recipient=cash?null:bankQr.recipient(catalogAccess.find(Resource.BRANCH,branch,branch));
        if(!cash && prepared.amount().signum()<=0) throw Problem.invalid("Số tiền chuyển khoản phải lớn hơn 0.");
        LinkedHashMap<String, Object> payload = new LinkedHashMap<>(form);
        if(recipient!=null) payload.put("_bank",recipient);
        payload.put("_created_by",user.id());
        String previousField = intent == PaymentIntent.UPGRADE ? "upgraded_from_id" : "renewed_from_id";
        Long previousMembershipId = (Long) form.get(previousField);
        NewPaymentOrder order = new NewPaymentOrder(
                branch, member, number(form, "plan_id"), previousMembershipId, intent,
                PaymentMethod.valueOf(input.paymentMethod().trim()), cash ? PaymentProvider.CASH : PaymentProvider.BANK_QR, key,
                prepared.amount(), prepared.credit(), json(payload), now, now.plusMinutes(ttlMinutes));
        long id = orders.create(order);
        return view(orders.find(id));
    }

    private boolean sameRequest(PaymentOrderData order,PaymentIntent intent,Map<String,Object> form) {
        LinkedHashMap<String, Object> saved = payload(order);
        saved.remove("_client_ip");
        saved.remove("_created_by");
        saved.remove("_bank");
        LinkedHashMap<String, Object> requested = new LinkedHashMap<>(form);
        if(intent == PaymentIntent.DAY_PASS)for(String field:List.of("plan_id","visit_on","nfc_uid")) {saved.remove(field);requested.remove(field);}
        try {
            return order.intent().equals(intent) && mapper.readTree(json(saved)).equals(mapper.readTree(json(requested)));
        } catch(java.io.IOException e) { throw new IllegalStateException(e); }
    }

    public PaymentResult get(SessionUser user,long id) {
        PaymentOrderData order = owned(user,id);
        return view(order);
    }

    public List<PaymentResult> recent(SessionUser user) {
        access.sell(user);
        if(user.branchId()==null) throw Problem.forbidden();
        LocalDateTime now = access.now();
        return orders.recent(user.branchId()).stream()
                .map(order -> PaymentOrderMapper.toSummary(order, displayStatus(order, now)))
                .toList();
    }

    private PaymentStatus displayStatus(PaymentOrderData order, LocalDateTime now) {
        if (order.status() == PaymentStatus.PENDING && !now.isBefore(order.expiresAt())) return PaymentStatus.EXPIRED;
        return order.status();
    }

    private PaymentOrderData owned(SessionUser user,long id) {
        access.sell(user);
        PaymentOrderData order = orders.find(id);
        if(order==null) throw Problem.missing("Không tìm thấy đơn thanh toán.");
        if(user.branchId()==null || order.branchId().longValue()!=user.branchId()) throw Problem.forbidden();
        return order;
    }

    public PaymentResult confirm(SessionUser user,long id) {
        PaymentOrderData initial = owned(user,id);
        if(!Set.of(PaymentProvider.CASH, PaymentProvider.BANK_QR).contains(initial.provider()))throw Problem.conflict("Đơn cổng cũ không dùng QR. Hủy đơn chờ và tạo lại bằng chuyển khoản QR.");
        try {
            return settlement.execute(transaction->{
                catalog.lockBranch(initial.branchId().longValue());
                PaymentOrderData order = owned(user,id);
                if(order.status() == PaymentStatus.SUCCEEDED)return view(order);
                if(order.status() != PaymentStatus.PENDING)throw Problem.conflict("Đơn đã kết thúc.");
                if(!access.now().isBefore(order.expiresAt())){
                    orders.status(id,PaymentStatus.EXPIRED,null,null,null,null,null);return view(orders.find(id));
                }
                try {fulfill(order,user,access.now());orders.flush();}
                catch(Problem|DataIntegrityViolationException failure){throw new FulfillmentFailure(failure);}
                return view(orders.find(id));
            });
        } catch(FulfillmentFailure failure) {
            // The entire entitlement transaction has rolled back, including Hibernate's persistence context.
            return settlement.execute(transaction->{
                catalog.lockBranch(initial.branchId().longValue());PaymentOrderData order = owned(user,id);
                // A cancellation/expiry between rollback and this transaction must not hide confirmed cash received.
                if(!Set.of(PaymentStatus.SUCCEEDED,PaymentStatus.REQUIRES_REVIEW).contains(order.status()))
                    orders.status(id,PaymentStatus.REQUIRES_REVIEW,"MANUAL",null,null,null,access.now());
                return view(orders.find(id));
            });
        }
    }
    private static final class FulfillmentFailure extends RuntimeException {
        FulfillmentFailure(RuntimeException cause){super(cause);}
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public PaymentResult cancel(SessionUser user,long id) {
        PaymentOrderData order = owned(user,id);
        catalog.lockBranch(order.branchId().longValue());
        order=owned(user,id);
        if(order.status() == PaymentStatus.PENDING)
            orders.status(id,PaymentStatus.CANCELLED,null,null,null,null,null);
        return view(orders.find(id));
    }

    private void fulfill(PaymentOrderData order,SessionUser user,LocalDateTime paidAt) {
        long entitlement=planSales.redeem(user,order.intent(),payload(order),
                order.amountVnd(), order.creditAmountVnd(),paidAt);
        boolean day=order.intent() == PaymentIntent.DAY_PASS;
        orders.status(order.id(),PaymentStatus.SUCCEEDED,"MANUAL",null,day?null:entitlement,day?entitlement:null,access.now());
    }
    private PaymentResult view(PaymentOrderData order) {
        PaymentStatus status = displayStatus(order, access.now());
        BankQrData bankQrData = null;
        String accessCode = null;
        LocalDate visitOn = null;
        if (order.provider() == PaymentProvider.BANK_QR && payload(order).get("_bank") instanceof Map<?, ?> bank) {
            Map<String, Object> recipient = new LinkedHashMap<>();
            bank.forEach((key, value) -> recipient.put(key.toString(), value));
            bankQrData = bankQr.checkout(recipient, order.id(), order.amountVnd());
        }
        if (status == PaymentStatus.SUCCEEDED && order.dayPassId() != null) {
            Map<String, Object> pass = catalogAccess.find(Resource.DAY_PASS, order.branchId(), order.dayPassId());
            accessCode = (String) pass.get("nfc_uid");
            visitOn = (LocalDate) pass.get("visit_on");
        }
        return PaymentOrderMapper.toResult(order, status, bankQrData, accessCode, visitOn);
    }

    private String json(Map<String,Object> value) {
        try { return mapper.writeValueAsString(value); }
        catch(java.io.IOException e) { throw new IllegalStateException(e); }
    }

    private LinkedHashMap<String,Object> payload(PaymentOrderData order) {
        try { return mapper.readValue(order.requestPayload(),new TypeReference<>() {}); }
        catch(java.io.IOException e) { throw new IllegalStateException("Không đọc được đơn thanh toán.",e); }
    }
}
