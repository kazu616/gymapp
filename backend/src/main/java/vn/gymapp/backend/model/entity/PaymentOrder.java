package vn.gymapp.backend.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import vn.gymapp.backend.model.enums.PaymentIntent;
import vn.gymapp.backend.model.enums.PaymentMethod;
import vn.gymapp.backend.model.enums.PaymentProvider;
import vn.gymapp.backend.model.enums.PaymentStatus;

@Entity
@Table(name="payment_order")
@DynamicInsert
public class PaymentOrder {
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

    @Column(name="previous_membership_id")
    public Long previousMembershipId;

    @Column(name="intent",columnDefinition="enum('PURCHASE','RENEW','UPGRADE','DAY_PASS')")
    @Enumerated(EnumType.STRING)
    public PaymentIntent intent;

    @Column(name="payment_method",columnDefinition="enum('CASH','TRANSFER','CARD')")
    @Enumerated(EnumType.STRING)
    public PaymentMethod paymentMethod;

    @Column(name="provider",columnDefinition="enum('CASH','BANK_QR','VNPAY')")
    @Enumerated(EnumType.STRING)
    public PaymentProvider provider;

    @Column(name="request_key",length=36)
    public String requestKey;

    @Column(name="vnp_txn_ref",length=100)
    public String vnpTxnRef;

    @Column(name="amount_vnd",precision=15,scale=0)
    public BigDecimal amountVnd;

    @Column(name="credit_amount_vnd",precision=15,scale=0)
    public BigDecimal creditAmountVnd=BigDecimal.ZERO;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name="request_payload",columnDefinition="json")
    public String requestPayload;

    @Column(name="status",length=24)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Enumerated(EnumType.STRING)
    public PaymentStatus status;

    @Column(name="provider_transaction_no",length=64)
    public String providerTransactionNo;

    @Column(name="provider_response_code",length=8)
    public String providerResponseCode;

    @Column(name="membership_id")
    public Long membershipId;

    @Column(name="day_pass_id")
    public Long dayPassId;

    @Column(name="created_at")
    public LocalDateTime createdAt;

    @Column(name="expires_at")
    public LocalDateTime expiresAt;

    @Column(name="settled_at")
    public LocalDateTime settledAt;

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
    @JoinColumn(name="previous_membership_id",insertable=false,updatable=false)
    public Membership previousMembership;

    @OneToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="membership_id",insertable=false,updatable=false)
    public Membership membership;

    @OneToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="day_pass_id",insertable=false,updatable=false)
    public DayPass dayPass;
}
