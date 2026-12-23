package vn.gymapp.backend.data.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name="member")
@DynamicInsert
public class Member {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    public Long id;

    @Column(name="branch_id")
    public Long branchId;

    @Column(name="coach_staff_id")
    public Long coachStaffId;

    @Column(name="full_name",length=120)
    public String fullName;

    @Column(name="date_of_birth")
    public LocalDate dateOfBirth;

    @Column(name="gender",columnDefinition="enum('FEMALE','MALE','OTHER')")
    public String gender;

    @Column(name="phone_e164",length=20)
    public String phoneE164;

    @Column(name="email",length=254)
    public String email;

    @Column(name="address",length=255)
    public String address;

    @Column(name="nfc_uid",length=64)
    public String nfcUid;

    @Column(name="note",length=500)
    public String note;

    @Column(name="is_active")
    public Boolean isActive=true;

    @Column(name="created_at",insertable=false,updatable=false)
    public LocalDateTime createdAt;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="branch_id",insertable=false,updatable=false)
    public Branch branch;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="coach_staff_id",insertable=false,updatable=false)
    public StaffAccount coach;
}
