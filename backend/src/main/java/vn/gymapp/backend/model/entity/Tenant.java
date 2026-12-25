package vn.gymapp.backend.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name="tenant")
@DynamicInsert
public class Tenant {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    public Long id;

    @Column(name="code",length=100)
    public String code;

    @Column(name="legal_name",length=200)
    public String legalName;

    @Column(name="tax_code",length=100)
    public String taxCode;

    @Column(name="billing_address",length=500)
    public String billingAddress;

    @Column(name="representative_name",length=200)
    public String representativeName;

    @Column(name="representative_phone",length=20)
    public String representativePhone;

    @Column(name="representative_email",length=254)
    public String representativeEmail;

    @Column(name="is_active")
    public Boolean isActive=true;

    @Column(name="created_at",insertable=false,updatable=false)
    public LocalDateTime createdAt;
}
