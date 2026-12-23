package vn.gymapp.backend.model.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class BranchMonthCostId implements Serializable {
    public Long branchId;
    public LocalDate periodMonth;
    public BranchMonthCostId() {}
    public BranchMonthCostId(Long branchId,LocalDate periodMonth) {this.branchId=branchId;this.periodMonth=periodMonth;}
    @Override public boolean equals(Object other) {return other instanceof BranchMonthCostId id && Objects.equals(branchId,id.branchId) && Objects.equals(periodMonth,id.periodMonth);}
    @Override public int hashCode() {return Objects.hash(branchId,periodMonth);}
}
