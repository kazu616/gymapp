package vn.gymapp.backend.model.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.DynamicInsert;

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
