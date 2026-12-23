package vn.gymapp.backend.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import vn.gymapp.backend.model.enums.PaymentMethod;

@Entity
@Table(name="day_pass")
@DynamicInsert
public class DayPass {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    public Long id;

    @Column(name="branch_id")
    public Long branchId;

    @Column(name="plan_id")
    public Long planId;

    @Column(name="guest_phone_key",length=32,columnDefinition="binary(32)")
    public byte[] guestPhoneKey;

    @Column(name="nfc_uid",length=64)
    public String nfcUid;

    @Column(name="visit_on")
    public LocalDate visitOn;

    @Column(name="paid_at")
    public LocalDateTime paidAt;

    @Column(name="paid_amount_vnd",precision=15,scale=0)
    public BigDecimal paidAmountVnd;

    @Column(name="payment_method",columnDefinition="enum('CASH','TRANSFER','CARD')")
    @Enumerated(EnumType.STRING)
    public PaymentMethod paymentMethod;

    @Column(name="voided_at")
    public LocalDateTime voidedAt;

    @Column(name="void_reason",length=255)
    public String voidReason;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="branch_id",insertable=false,updatable=false)
    public Branch branch;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="plan_id",insertable=false,updatable=false)
    public Plan plan;
}
