package vn.gymapp.backend.model.entity;

import jakarta.persistence.*;

import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import vn.gymapp.backend.model.enums.Gender;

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

    @Column(name="full_name",length=200)
    public String fullName;

    @Column(name="date_of_birth")
    public LocalDate dateOfBirth;

    @Column(name="gender",columnDefinition="enum('FEMALE','MALE','OTHER')")
    @Enumerated(EnumType.STRING)
    public Gender gender;

    @Column(name="phone_e164",length=20)
    public String phoneE164;

    @Column(name="cccd",length=12)
    public String cccd;

    @Column(name="email",length=254)
    public String email;

    @Column(name="address",length=500)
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
