package vn.gymapp.backend.model.entity;

import java.io.Serializable;
import java.util.Objects;

public class PlanServiceId implements Serializable {
    public Long planId;
    public Long serviceId;
    public PlanServiceId() {}
    public PlanServiceId(Long planId,Long serviceId) {this.planId=planId;this.serviceId=serviceId;}
    @Override public boolean equals(Object other) {return other instanceof PlanServiceId id && Objects.equals(planId,id.planId) && Objects.equals(serviceId,id.serviceId);}
    @Override public int hashCode() {return Objects.hash(planId,serviceId);}
}
