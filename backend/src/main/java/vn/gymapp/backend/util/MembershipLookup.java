package vn.gymapp.backend.util;

import java.time.LocalDateTime;
import java.util.*;
import vn.gymapp.backend.model.enums.MembershipStatus;
import vn.gymapp.backend.service.dto.membership.MembershipData;
import vn.gymapp.backend.service.dto.membership.PlanData;

/** Shared selection rules for the list filters and the member detail. */
public final class MembershipLookup {
    private final Map<Long,MembershipData> selected=new HashMap<>();
    private final Map<Long,PlanData> plans=new HashMap<>();
    private final Set<Long> renewed=new HashSet<>();
    private final Set<Long> remaining=new HashSet<>();
    private final Set<Long> pending=new HashSet<>();
    private final List<MembershipData> valid=new ArrayList<>();
    private final LocalDateTime now;
    public MembershipLookup(List<MembershipData> memberships,List<PlanData> planRows,LocalDateTime now){
        this.now=now;planRows.forEach(p->plans.put(p.id(),p));
        Comparator<MembershipData> order = Comparator.comparingInt((MembershipData m)->priority(m,now))
                .thenComparing(m->m.endsAt(),Comparator.reverseOrder()).thenComparing(m->m.id(),Comparator.reverseOrder());
        for(MembershipData m:memberships){
            if(m.voidedAt()==null&&m.renewedFromId()!=null)renewed.add(m.renewedFromId());
            if(m.voidedAt()!=null||m.supersededAt()!=null)continue;
            valid.add(m);
            if(m.endsAt().isAfter(now))remaining.add(m.memberId());
            if(m.startsAt().isAfter(now))pending.add(m.memberId());
            selected.merge(m.memberId(),m,(a,b)->order.compare(a,b)<=0?a:b);
        }
    }
    public static int priority(MembershipData m,LocalDateTime now){return !m.startsAt().isAfter(now)&&m.endsAt().isAfter(now)?0:m.startsAt().isAfter(now)?1:2;}
    public static LocalDateTime renewalDeadline(LocalDateTime end){return end.minusNanos(1).toLocalDate().plusDays(4).atStartOfDay();}
    public Map<String,Object> plan(long member){
        MembershipData m = selected.get(member);if(m==null)return null;PlanData p = plans.get(m.planId());
        return RowUtil.of("current_membership_id",m.id(),"plan_id",m.planId(),"plan_name",p.name(),"plan_starts_at",m.startsAt(),
                "plan_ends_at",m.endsAt(),"plan_active",p.isActive(),"package_value_vnd",m.paidAmountVnd().add(m.creditAmountVnd()),
                "current_plan_price_vnd",p.listPriceVnd(),"has_renewal",renewed.contains(m.id())?1:0);
    }
    public Map<String,Object> filterFields(long member){
        MembershipData m = selected.get(member);if(m==null)return RowUtil.of("plan_name",null,"plan_ends_at",null,"membership_status",MembershipStatus.NONE.name());
        String state=now.isBefore(m.startsAt())?MembershipStatus.SCHEDULED.name():now.isBefore(m.endsAt())?MembershipStatus.CURRENT.name():
                !renewed.contains(m.id())&&now.isBefore(renewalDeadline(m.endsAt()))?MembershipStatus.RENEWABLE.name():MembershipStatus.EXPIRED.name();
        return RowUtil.of("plan_name",plans.get(m.planId()).name(),"plan_ends_at",m.endsAt(),"membership_status",state);
    }

    public boolean hasRemaining(long member){return remaining.contains(member);}
    public boolean hasPending(long member){return pending.contains(member);}
    public boolean holdsPlan(long plan){
        return valid.stream().anyMatch(m->m.planId()==plan && (m.endsAt().isAfter(now)
                || !renewed.contains(m.id())&&now.isBefore(renewalDeadline(m.endsAt()))));
    }
}
