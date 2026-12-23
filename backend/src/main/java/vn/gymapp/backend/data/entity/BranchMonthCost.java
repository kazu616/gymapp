package vn.gymapp.backend.data.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name="branch_month_cost")
@DynamicInsert
@IdClass(BranchMonthCostId.class)
public class BranchMonthCost {
    @Id
    @Column(name="branch_id")
    public Long branchId;

    @Id
    @Column(name="period_month")
    public LocalDate periodMonth;

    @Column(name="electricity_kwh",precision=12,scale=3)
    public BigDecimal electricityKwh;

    @Column(name="electricity_rate_vnd",precision=12,scale=2)
    public BigDecimal electricityRateVnd;

    @Column(name="water_m3",precision=12,scale=3)
    public BigDecimal waterM3;

    @Column(name="water_rate_vnd",precision=12,scale=2)
    public BigDecimal waterRateVnd;

    @Column(name="payroll_vnd",precision=15,scale=0)
    public BigDecimal payrollVnd;

    @Column(name="other_operating_vnd",precision=15,scale=0)
    public BigDecimal otherOperatingVnd=BigDecimal.ZERO;

    @Column(name="note",length=500)
    public String note;

    @Column(name="updated_at",insertable=false,updatable=false)
    public LocalDateTime updatedAt;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="branch_id",insertable=false,updatable=false)
    public Branch branch;
}
