package vn.gymapp.backend.data.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name="plan_service")
@DynamicInsert
@IdClass(PlanServiceId.class)
public class PlanService {
    @Column(name="branch_id")
    public Long branchId;

    @Id
    @Column(name="plan_id")
    public Long planId;

    @Id
    @Column(name="service_id")
    public Long serviceId;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="branch_id",insertable=false,updatable=false)
    public Branch branch;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="plan_id",insertable=false,updatable=false)
    public Plan plan;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="service_id",insertable=false,updatable=false)
    public GymService service;
}
