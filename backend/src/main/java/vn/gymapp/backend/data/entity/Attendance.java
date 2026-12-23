package vn.gymapp.backend.data.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name="attendance")
@DynamicInsert
public class Attendance {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    public Long id;

    @Column(name="branch_id")
    public Long branchId;

    @Column(name="membership_id")
    public Long membershipId;

    @Column(name="day_pass_id")
    public Long dayPassId;

    @Column(name="staff_id")
    public Long staffId;

    @Column(name="nfc_uid",length=64)
    public String nfcUid;

    @Column(name="checked_in_at")
    public LocalDateTime checkedInAt;

    @Column(name="checked_out_at")
    public LocalDateTime checkedOutAt;

    @Column(name="open_nfc_uid",length=64,insertable=false,updatable=false)
    public String openNfcUid;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="branch_id",insertable=false,updatable=false)
    public Branch branch;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="membership_id",insertable=false,updatable=false)
    public Membership membership;

    @OneToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="day_pass_id",insertable=false,updatable=false)
    public DayPass dayPass;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="staff_id",insertable=false,updatable=false)
    public StaffAccount staff;
}
