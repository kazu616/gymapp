package vn.gymapp.backend.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import vn.gymapp.backend.model.enums.Gender;
import vn.gymapp.backend.model.enums.StaffRole;

@Entity
@Table(name="staff_account")
@DynamicInsert
public class StaffAccount {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    public Long id;

    @Column(name="branch_id")
    public Long branchId;

    @Column(name="tenant_id")
    public Long tenantId;

    @Column(name="full_name",length=200)
    public String fullName;

    @Column(name="date_of_birth")
    public LocalDate dateOfBirth;

    @Column(name="gender",columnDefinition="enum('FEMALE','MALE','OTHER')")
    @Enumerated(EnumType.STRING)
    public Gender gender;

    @Column(name="phone",length=20)
    public String phone;

    @Column(name="email",length=254)
    public String email;

    @Column(name="address",length=500)
    public String address;

    @Column(name="role",columnDefinition="enum('PLATFORM_ADMIN','TENANT_ADMIN','BRANCH_ADMIN','PT','ATTENDANT')")
    @Enumerated(EnumType.STRING)
    public StaffRole role;

    @Column(name="monthly_salary_vnd",precision=15,scale=0)
    public BigDecimal monthlySalaryVnd;

    @Column(name="hired_on")
    public LocalDate hiredOn;

    @Column(name="shift_starts_at")
    public LocalTime shiftStartsAt;

    @Column(name="shift_ends_at")
    public LocalTime shiftEndsAt;

    @Column(name="nfc_uid",length=64)
    public String nfcUid;

    @Column(name="username",length=200)
    public String username;

    @Column(name="password_hash",length=255)
    public String passwordHash;

    @Column(name="is_active")
    public Boolean isActive=true;

    @Column(name="created_at",insertable=false,updatable=false)
    public LocalDateTime createdAt;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="branch_id",insertable=false,updatable=false)
    public Branch branch;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="tenant_id",insertable=false,updatable=false)
    public Tenant tenant;
}
