package vn.gymapp.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import vn.gymapp.backend.data.Catalog;
import vn.gymapp.backend.data.PaymentOrders;
import static vn.gymapp.backend.service.Inputs.*;

@Service
public class Payments {
    private final PaymentOrders orders;
    private final Catalog catalog;
    private final Access access;
    private final Directory directory;
    private final Visits visits;
    private final BankQr bankQr;
    private final ObjectMapper mapper;
    private final long ttlMinutes;
    private final TransactionTemplate settlement;

    public Payments(PaymentOrders orders,Catalog catalog,Access access,Directory directory,Visits visits,
            BankQr bankQr,ObjectMapper mapper,PlatformTransactionManager transactions,
            @Value("${GYM_PAYMENT_TTL_MINUTES:15}") long ttlMinutes) {
        this.orders=orders;
        this.catalog=catalog;
        this.access=access;
        this.directory=directory;
        this.visits=visits;
        this.bankQr=bankQr;
        this.mapper=mapper;
        this.ttlMinutes=ttlMinutes;
        settlement=new TransactionTemplate(transactions);
        settlement.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        settlement.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        if(ttlMinutes<1 || ttlMinutes>1440) throw new IllegalArgumentException("Thời hạn đơn cần từ 1 đến 1440 phút.");
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Map<String,Object> create(Access.User user,String intent,Map<String,Object> input) {
        long branch=directory.lockOperations(user,true);
        String key=required(input,"request_key");
        try { key=UUID.fromString(key).toString(); }
        catch(IllegalArgumentException e) { throw Problem.invalid("Mã yêu cầu thanh toán không hợp lệ."); }
        var form=new LinkedHashMap<String,Object>();
        form.put("payment_method",required(input,"payment_method"));
        if(!Set.of("CASH","TRANSFER").contains(form.get("payment_method"))) throw Problem.invalid("Chỉ hỗ trợ tiền mặt hoặc chuyển khoản QR.");
        if(intent.equals("DAY_PASS")) {
            form.put("phone",phone(required(input,"phone")));
        } else {
            form.put("plan_id",id(input,"plan_id"));
            form.put("member_id",id(input,"member_id"));
            if(intent.equals("RENEW")) form.put("renewed_from_id",id(input,"renewed_from_id"));
            if(intent.equals("UPGRADE")) form.put("upgraded_from_id",id(input,"upgraded_from_id"));
        }
        var now=access.now();
        orders.expire(branch,now);
        var previous=orders.byRequest(key);
        if(previous!=null) {
            if(number(previous,"branch_id")!=branch || !sameRequest(previous,intent,form))
                throw Problem.conflict("Mã yêu cầu đã thuộc một giao dịch khác.");
            return view(previous);
        }
        Long member=form.get("member_id")==null?null:((Number)form.get("member_id")).longValue();
        var pending=intent.equals("DAY_PASS")?orders.pendingDayPhone(branch,form.get("phone").toString(),now):orders.pending(branch,member,null,now);
        if(pending!=null) {
            if(!sameRequest(pending,intent,form))
                throw Problem.conflict("Khách đang có một đơn chờ thanh toán. Mở lại đơn đó hoặc hủy trước khi lập đơn khác.");
            return view(pending);
        }
        if(intent.equals("DAY_PASS")) {
            var offer=visits.dayOffer(user);
            form.put("plan_id",offer.get("plan_id"));form.put("visit_on",now.toLocalDate().toString());
            form.put("nfc_uid",visits.allocateDayCode(branch));
        }
        var prepared=visits.quote(user,intent,form);
        boolean cash="CASH".equals(form.get("payment_method"));
        Map<String,Object> recipient=cash?null:bankQr.recipient(directory.find(Catalog.Resource.BRANCH,branch,branch));
        if(!cash && prepared.amount().signum()<=0) throw Problem.invalid("Số tiền chuyển khoản phải lớn hơn 0.");
        var payload=new LinkedHashMap<>(form);
        if(recipient!=null) payload.put("_bank",recipient);
        payload.put("_created_by",user.id());
        var row=new LinkedHashMap<String,Object>();
        row.put("branch_id",branch);
        row.put("member_id",member);
        row.put("plan_id",form.get("plan_id"));
        row.put("previous_membership_id",form.get(intent.equals("UPGRADE")?"upgraded_from_id":"renewed_from_id"));
        row.put("intent",intent);
        row.put("payment_method",form.get("payment_method"));
        row.put("provider",cash?"CASH":"BANK_QR");
        row.put("request_key",key);
        row.put("vnp_txn_ref",null);
        row.put("amount_vnd",prepared.amount());
        row.put("credit_amount_vnd",prepared.credit());
        row.put("request_payload",json(payload));
        row.put("status","PENDING");
        row.put("created_at",now);
        row.put("expires_at",now.plusMinutes(ttlMinutes));
        long id=orders.create(row);
        return view(orders.find(id));
    }

    private boolean sameRequest(Map<String,Object> order,String intent,Map<String,Object> form) {
        var saved=payload(order);
        saved.remove("_client_ip");
        saved.remove("_created_by");
        saved.remove("_bank");
        var requested=new LinkedHashMap<>(form);
        if(intent.equals("DAY_PASS"))for(String field:List.of("plan_id","visit_on","nfc_uid")) {saved.remove(field);requested.remove(field);}
        try {
            return order.get("intent").equals(intent) && mapper.readTree(json(saved)).equals(mapper.readTree(json(requested)));
        } catch(java.io.IOException e) { throw new IllegalStateException(e); }
    }

    public Map<String,Object> get(Access.User user,long id) {
        var order=owned(user,id);
        return view(order);
    }

    public List<Map<String,Object>> recent(Access.User user) {
        access.sell(user);
        if(user.branchId()==null) throw Problem.forbidden();
        return orders.recent(user.branchId()).stream().map(row->{
            var copy=new LinkedHashMap<>(row);
            if("PENDING".equals(copy.get("status")) && !access.now().isBefore(datetime(copy.get("expires_at"))))
                copy.put("status","EXPIRED");
            return (Map<String,Object>)copy;
        }).toList();
    }

    private Map<String,Object> owned(Access.User user,long id) {
        access.sell(user);
        var order=orders.find(id);
        if(order==null) throw Problem.missing("Không tìm thấy đơn thanh toán.");
        if(user.branchId()==null || number(order,"branch_id")!=user.branchId()) throw Problem.forbidden();
        return order;
    }

    public Map<String,Object> confirm(Access.User user,long id) {
        var initial=owned(user,id);
        if(!Set.of("CASH","BANK_QR").contains(initial.get("provider")))throw Problem.conflict("Đơn cổng cũ không dùng QR. Hủy đơn chờ và tạo lại bằng chuyển khoản QR.");
        try {
            return settlement.execute(transaction->{
                catalog.lockBranch(number(initial,"branch_id"));
                var order=owned(user,id);
                if("SUCCEEDED".equals(order.get("status")))return view(order);
                if(!"PENDING".equals(order.get("status")))throw Problem.conflict("Đơn đã kết thúc.");
                if(!access.now().isBefore(datetime(order.get("expires_at")))){
                    orders.status(id,"EXPIRED",null,null,null,null,null);return view(orders.find(id));
                }
                try {fulfill(order,user,access.now());orders.flush();}
                catch(Problem|DataIntegrityViolationException failure){throw new FulfillmentFailure(failure);}
                return view(orders.find(id));
            });
        } catch(FulfillmentFailure failure) {
            // The entire entitlement transaction has rolled back, including Hibernate's persistence context.
            return settlement.execute(transaction->{
                catalog.lockBranch(number(initial,"branch_id"));var order=owned(user,id);
                // A cancellation/expiry between rollback and this transaction must not hide confirmed cash received.
                if(!Set.of("SUCCEEDED","REQUIRES_REVIEW").contains(order.get("status")))
                    orders.status(id,"REQUIRES_REVIEW","MANUAL",null,null,null,access.now());
                return view(orders.find(id));
            });
        }
    }
    private static final class FulfillmentFailure extends RuntimeException {
        FulfillmentFailure(RuntimeException cause){super(cause);}
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Map<String,Object> cancel(Access.User user,long id) {
        var order=owned(user,id);
        catalog.lockBranch(number(order,"branch_id"));
        order=owned(user,id);
        if("PENDING".equals(order.get("status")))
            orders.status(id,"CANCELLED",null,null,null,null,null);
        return view(orders.find(id));
    }

    private void fulfill(Map<String,Object> order,Access.User user,LocalDateTime paidAt) {
        long entitlement=visits.redeem(user,order.get("intent").toString(),payload(order),
                new BigDecimal(order.get("amount_vnd").toString()),new BigDecimal(order.get("credit_amount_vnd").toString()),paidAt);
        boolean day="DAY_PASS".equals(order.get("intent"));
        orders.status(number(order,"id"),"SUCCEEDED","MANUAL",null,day?null:entitlement,day?entitlement:null,access.now());
    }
    private Map<String,Object> view(Map<String,Object> order) {
        var result=new LinkedHashMap<>(order);
        var data=payload(order);
        result.remove("request_payload");
        if("PENDING".equals(result.get("status")) && !access.now().isBefore(datetime(order.get("expires_at"))))
            result.put("status","EXPIRED");
        if("BANK_QR".equals(result.get("provider")) && data.get("_bank") instanceof Map<?,?> bank) {
            var recipient=new LinkedHashMap<String,Object>();
            bank.forEach((key,value)->recipient.put(key.toString(),value));
            result.put("bank_qr",bankQr.checkout(recipient,number(order,"id"),new BigDecimal(order.get("amount_vnd").toString())));
        }
        if("SUCCEEDED".equals(result.get("status")) && order.get("day_pass_id")!=null) {
            var pass=directory.find(Catalog.Resource.DAY_PASS,number(order,"branch_id"),number(order,"day_pass_id"));
            result.put("access_code",pass.get("nfc_uid"));result.put("visit_on",pass.get("visit_on"));
        }
        return result;
    }

    private String json(Map<String,Object> value) {
        try { return mapper.writeValueAsString(value); }
        catch(java.io.IOException e) { throw new IllegalStateException(e); }
    }

    private LinkedHashMap<String,Object> payload(Map<String,Object> order) {
        try { return mapper.readValue(order.get("request_payload").toString(),new TypeReference<>() {}); }
        catch(java.io.IOException e) { throw new IllegalStateException("Không đọc được đơn thanh toán.",e); }
    }
}
