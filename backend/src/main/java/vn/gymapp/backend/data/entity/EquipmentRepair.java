package vn.gymapp.backend.data.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name="equipment_repair")
@DynamicInsert
public class EquipmentRepair {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    public Long id;

    @Column(name="branch_id")
    public Long branchId;

    @Column(name="equipment_id")
    public Long equipmentId;

    @Column(name="started_at")
    public LocalDateTime startedAt;

    @Column(name="finished_at")
    public LocalDateTime finishedAt;

    @Column(name="cost_vnd",precision=15,scale=0)
    public BigDecimal costVnd;

    @Column(name="note",length=500)
    public String note;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="branch_id",insertable=false,updatable=false)
    public Branch branch;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="equipment_id",insertable=false,updatable=false)
    public Equipment equipment;
}
