package vn.gymapp.backend.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.data.entity.PaymentOrder;

@Repository
@Transactional(readOnly=true)
public class PaymentOrders {
    private final EntityAccess db;
    private final ObjectMapper mapper;
    public PaymentOrders(EntityAccess db,ObjectMapper mapper){this.db=db;this.mapper=mapper;}
    public Map<String,Object> find(long id){return db.row(db.fresh(PaymentOrder.class,id));}
    public Map<String,Object> byRequest(String key){return db.row(db.first(PaymentOrder.class,"from PaymentOrder o where o.requestKey=?1",key));}
    public Map<String,Object> byReference(String ref){return db.row(db.first(PaymentOrder.class,"from PaymentOrder o where o.vnpTxnRef=?1",ref));}
    @Transactional
    public void expire(long branch,LocalDateTime now){
        for(var o:db.query(PaymentOrder.class,"from PaymentOrder o where o.branchId=?1 and o.status='PENDING' and o.expiresAt<=?2",branch,now))db.update(o,Map.of("status","EXPIRED"));
    }
    private List<PaymentOrder> pending(long branch,LocalDateTime now){return db.query(PaymentOrder.class,"from PaymentOrder o where o.branchId=?1 and o.status='PENDING' and o.expiresAt>?2 order by o.id",branch,now);}
    public Map<String,Object> pending(long branch,Long member,String code,LocalDateTime now){
        if(member!=null)return db.row(db.first(PaymentOrder.class,"from PaymentOrder o where o.branchId=?1 and o.memberId=?2 and o.status='PENDING' and o.expiresAt>?3 order by o.id",branch,member,now));
        return pending(branch,now).stream().filter(o->Objects.equals(payload(o,"nfc_uid"),code)).findFirst().map(db::row).orElse(null);
    }
    public Map<String,Object> pendingDayPhone(long branch,String phone,LocalDateTime now){
        return pending(branch,now).stream().filter(o->o.intent.equals("DAY_PASS")&&Objects.equals(payload(o,"phone"),phone)).findFirst().map(db::row).orElse(null);
    }
    private String payload(PaymentOrder order,String field){
        try{var node=mapper.readTree(order.requestPayload).path(field);return node.isNull()||node.isMissingNode()?null:node.asText();}
        catch(java.io.IOException e){throw new IllegalStateException("Dữ liệu đơn thanh toán không hợp lệ.",e);}
    }
    @Transactional public long create(Map<String,Object> values){return (Long)db.create("payment_order",values);}
    @Transactional
    public void status(long id,String status,String code,String transaction,Long membership,Long pass,LocalDateTime settled){
        var order=db.get(PaymentOrder.class,id);
        db.update(order,Rows.of("status",status,"provider_response_code",code,"provider_transaction_no",transaction,
                "membership_id",membership,"day_pass_id",pass,"settled_at",settled));
    }
    public void flush(){db.flush();}
    public List<Map<String,Object>> recent(long branch){
        return db.query(PaymentOrder.class,"from PaymentOrder o where o.branchId=?1 order by o.id desc",branch).stream().limit(100)
                .map(o->{var row=db.row(o);row.keySet().retainAll(Set.of("id","intent","payment_method","amount_vnd","credit_amount_vnd","status","created_at","expires_at","settled_at","provider_transaction_no","member_id","membership_id","day_pass_id"));return row;}).toList();
    }
}