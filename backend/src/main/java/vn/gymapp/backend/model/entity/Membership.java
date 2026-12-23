package vn.gymapp.backend.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import vn.gymapp.backend.model.enums.PaymentMethod;

@Entity
@Table(name="membership")
@DynamicInsert
public class Membership {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    public Long id;

    @Column(name="branch_id")
    public Long branchId;

    @Column(name="member_id")
    public Long memberId;

    @Column(name="plan_id")
    public Long planId;

    @Column(name="renewed_from_id")
    public Long renewedFromId;

    @Column(name="buyer_phone_key",length=32,columnDefinition="binary(32)")
    public byte[] buyerPhoneKey;

    @Column(name="starts_at")
    public LocalDateTime startsAt;

    @Column(name="ends_at")
    public LocalDateTime endsAt;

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

    @Column(name="live_renewal_id",insertable=false,updatable=false)
    public Long liveRenewalId;

    @Column(name="upgraded_from_id")
    public Long upgradedFromId;

    @Column(name="credit_amount_vnd",precision=15,scale=0)
    public BigDecimal creditAmountVnd=BigDecimal.ZERO;

    @Column(name="superseded_at")
    public LocalDateTime supersededAt;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="branch_id",insertable=false,updatable=false)
    public Branch branch;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="member_id",insertable=false,updatable=false)
    public Member member;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="plan_id",insertable=false,updatable=false)
    public Plan plan;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="renewed_from_id",insertable=false,updatable=false)
    public Membership renewedFrom;

    @OneToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="upgraded_from_id",insertable=false,updatable=false)
    public Membership upgradedFrom;
}
