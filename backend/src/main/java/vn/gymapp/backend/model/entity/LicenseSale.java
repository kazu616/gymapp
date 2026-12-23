package vn.gymapp.backend.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import vn.gymapp.backend.model.enums.PaymentMethod;

@Entity
@Table(name="license_sale")
@DynamicInsert
public class LicenseSale {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    public Long id;

    @Column(name="branch_id")
    public Long branchId;

    @Column(name="license_uuid",length=36)
    public String licenseUuid;

    @Column(name="starts_at")
    public LocalDateTime startsAt;

    @Column(name="expires_at")
    public LocalDateTime expiresAt;

    @Column(name="amount_vnd",precision=15,scale=0)
    public BigDecimal amountVnd;

    @Column(name="payment_method",columnDefinition="enum('CASH','TRANSFER','CARD')")
    @Enumerated(EnumType.STRING)
    public PaymentMethod paymentMethod;

    @Column(name="paid_at")
    public LocalDateTime paidAt;

    @Column(name="issued_at")
    public LocalDateTime issuedAt;

    @Lob
    @Column(name="signed_payload",columnDefinition="mediumblob")
    public byte[] signedPayload;

    @Column(name="revoked_at")
    public LocalDateTime revokedAt;

    @Column(name="revocation_note",length=255)
    public String revocationNote;

    @Column(name="created_at",insertable=false,updatable=false)
    public LocalDateTime createdAt;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="branch_id",insertable=false,updatable=false)
    public Branch branch;
}
