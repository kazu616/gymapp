package vn.gymapp.backend.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import vn.gymapp.backend.model.enums.DurationUnit;
import vn.gymapp.backend.model.enums.PlanKind;

@Entity
@Table(name="plan")
@DynamicInsert
public class Plan {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    public Long id;

    @Column(name="branch_id")
    public Long branchId;

    @Column(name="code",length=100)
    public String code;

    @Column(name="name",length=200)
    public String name;

    @Column(name="kind",columnDefinition="enum('DAY_PASS','MEMBERSHIP')")
    @Enumerated(EnumType.STRING)
    public PlanKind kind;

    @Column(name="duration_value")
    public Integer durationValue;

    @Column(name="duration_unit",columnDefinition="enum('DAY','MONTH')")
    @Enumerated(EnumType.STRING)
    public DurationUnit durationUnit;

    @Column(name="access_windows",columnDefinition="set('AM','PM','ALL_DAY')")
    public String accessWindows;

    @Column(name="list_price_vnd",precision=15,scale=0)
    public BigDecimal listPriceVnd;

    @Column(name="description",length=500)
    public String description;

    @Column(name="is_active")
    public Boolean isActive=true;

    @Column(name="created_at",insertable=false,updatable=false)
    public LocalDateTime createdAt;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="branch_id",insertable=false,updatable=false)
    public Branch branch;
}
