package vn.gymapp.backend.data.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name="branch")
@DynamicInsert
public class Branch {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    public Long id;

    @Column(name="tenant_id")
    public Long tenantId;

    @Column(name="code",length=32)
    public String code;

    @Column(name="name",length=160)
    public String name;

    @Column(name="address",length=255)
    public String address;

    @Column(name="opened_on")
    public LocalDate openedOn;

    @Column(name="opens_at")
    public LocalTime opensAt;

    @Column(name="closes_at")
    public LocalTime closesAt;

    @Column(name="bank_name",length=100)
    public String bankName;

    @Column(name="bank_account_no",length=34)
    public String bankAccountNo;

    @Column(name="bank_account_holder",length=120)
    public String bankAccountHolder;

    @Column(name="payment_methods",columnDefinition="set('CASH','TRANSFER','CARD')")
    public String paymentMethods;

    @Column(name="is_active")
    public Boolean isActive=true;

    @Column(name="created_at",insertable=false,updatable=false)
    public LocalDateTime createdAt;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="tenant_id",insertable=false,updatable=false)
    public Tenant tenant;
}
