package vn.gymapp.backend.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import vn.gymapp.backend.model.enums.EquipmentStatus;

@Entity
@Table(name="equipment")
@DynamicInsert
public class Equipment {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="id")
    public Long id;

    @Column(name="branch_id")
    public Long branchId;

    @Column(name="asset_code",length=100)
    public String assetCode;

    @Column(name="name",length=200)
    public String name;

    @Column(name="model_name",length=200)
    public String modelName;

    @Column(name="status",columnDefinition="enum('ACTIVE','OUT_OF_SERVICE','IN_REPAIR','RETIRED')")
    @Enumerated(EnumType.STRING)
    public EquipmentStatus status;

    @Column(name="unit_price_vnd",precision=15,scale=0)
    public BigDecimal unitPriceVnd;

    @Column(name="purchased_on")
    public LocalDate purchasedOn;

    @Column(name="note",length=500)
    public String note;

    @Column(name="created_at",insertable=false,updatable=false)
    public LocalDateTime createdAt;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="branch_id",insertable=false,updatable=false)
    public Branch branch;
}
