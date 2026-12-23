package vn.gymapp.backend.service.payment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.PaymentOrder;
import vn.gymapp.backend.model.enums.PaymentIntent;
import vn.gymapp.backend.model.enums.PaymentStatus;
import vn.gymapp.backend.repository.*;
import vn.gymapp.backend.service.dto.payment.NewPaymentOrder;
import vn.gymapp.backend.service.dto.payment.PaymentOrderData;
import vn.gymapp.backend.service.mapper.PaymentOrderMapper;

@Service
@Transactional(readOnly=true)
public class PaymentOrderService {
    private final EntityRepository db;
    private final ObjectMapper mapper;
    private final PaymentOrderRepository paymentOrderRepository;

    public PaymentOrderService(
            EntityRepository db,
            ObjectMapper mapper,
            PaymentOrderRepository paymentOrderRepository) {
        this.db = db;
        this.mapper = mapper;
        this.paymentOrderRepository = paymentOrderRepository;
    }

    public PaymentOrderData find(long id) {
        return PaymentOrderMapper.toData(db.fresh(PaymentOrder.class, id));
    }

    public PaymentOrderData byRequest(String requestKey) {
        PaymentOrder order = paymentOrderRepository.findByRequestKey(requestKey);
        return PaymentOrderMapper.toData(db.unwrap(order, PaymentOrder.class));
    }

    @Transactional
    public void expire(long branch,LocalDateTime now){
        for(PaymentOrder o:db.unwrap(paymentOrderRepository.expiredOrders(branch, now), PaymentOrder.class))o.status = PaymentStatus.EXPIRED;
    }
    private List<PaymentOrder> pending(long branch,LocalDateTime now){return db.unwrap(paymentOrderRepository.pendingOrders(branch, now), PaymentOrder.class);}
    public PaymentOrderData pendingForMember(long branch, long member, LocalDateTime now) {
        return paymentOrderRepository.pendingForMember(branch, member, now, PageRequest.of(0, 1))
                .stream().findFirst()
                .map(order -> PaymentOrderMapper.toData(db.unwrap(order, PaymentOrder.class)))
                .orElse(null);
    }

    public PaymentOrderData pendingDayPhone(long branch, String phone, LocalDateTime now) {
        return pending(branch, now).stream()
                .filter(order -> order.intent == PaymentIntent.DAY_PASS && Objects.equals(payload(order, "phone"), phone))
                .findFirst().map(PaymentOrderMapper::toData).orElse(null);
    }

    private String payload(PaymentOrder order,String field){
        try{JsonNode node = mapper.readTree(order.requestPayload).path(field);return node.isNull()||node.isMissingNode()?null:node.asText();}
        catch(java.io.IOException e){throw new IllegalStateException("Dữ liệu đơn thanh toán không hợp lệ.",e);}
    }
    @Transactional
    public long create(NewPaymentOrder input) {
        PaymentOrder order = PaymentOrderMapper.toEntity(input);
        return paymentOrderRepository.saveAndFlush(order).id;
    }
    @Transactional
    public void status(long id,PaymentStatus status,String code,String transaction,Long membership,Long pass,LocalDateTime settled){
        PaymentOrder order = db.get(PaymentOrder.class,id);
        order.status = status;
        order.providerResponseCode = code;
        order.providerTransactionNo = transaction;
        order.membershipId = membership;
        order.dayPassId = pass;
        order.settledAt = settled;
        paymentOrderRepository.flush();
    }
    public void flush(){db.flush();}
    public List<PaymentOrderData> recent(long branch) {
        List<PaymentOrder> orders = paymentOrderRepository.findTop100ByBranchIdOrderByIdDesc(branch);
        return db.unwrap(orders, PaymentOrder.class).stream().map(PaymentOrderMapper::toData).toList();
    }
}
