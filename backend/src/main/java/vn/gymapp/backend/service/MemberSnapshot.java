package vn.gymapp.backend.service;

import java.time.LocalDateTime;
import java.util.*;
import vn.gymapp.backend.data.entity.*;

/** Shared selection rules for the list filters and the member detail. */
final class MemberSnapshot {
    private final Map<Long,Membership> selected=new HashMap<>();
    private final Map<Long,Plan> plans=new HashMap<>();
    private final Set<Long> renewed=new HashSet<>();
    private final Set<Long> remaining=new HashSet<>();
    private final Set<Long> pending=new HashSet<>();
    private final List<Membership> valid=new ArrayList<>();
    private final LocalDateTime now;
    MemberSnapshot(List<Membership> memberships,List<Plan> planRows,LocalDateTime now){
        this.now=now;planRows.forEach(p->plans.put(p.id,p));
        var order=Comparator.comparingInt((Membership m)->priority(m,now))
                .thenComparing(m->m.endsAt,Comparator.reverseOrder()).thenComparing(m->m.id,Comparator.reverseOrder());
        for(var m:memberships){
            if(m.voidedAt==null&&m.renewedFromId!=null)renewed.add(m.renewedFromId);
            if(m.voidedAt!=null||m.supersededAt!=null)continue;
            valid.add(m);
            if(m.endsAt.isAfter(now))remaining.add(m.memberId);
            if(m.startsAt.isAfter(now))pending.add(m.memberId);
            selected.merge(m.memberId,m,(a,b)->order.compare(a,b)<=0?a:b);
        }
    }
    static int priority(Membership m,LocalDateTime now){return !m.startsAt.isAfter(now)&&m.endsAt.isAfter(now)?0:m.startsAt.isAfter(now)?1:2;}
    static LocalDateTime renewalDeadline(LocalDateTime end){return end.minusNanos(1).toLocalDate().plusDays(4).atStartOfDay();}
    Map<String,Object> plan(long member){
        var m=selected.get(member);if(m==null)return null;var p=plans.get(m.planId);
        return fields("current_membership_id",m.id,"plan_id",m.planId,"plan_name",p.name,"plan_starts_at",m.startsAt,
                "plan_ends_at",m.endsAt,"plan_active",p.isActive,"package_value_vnd",m.paidAmountVnd.add(m.creditAmountVnd),
                "current_plan_price_vnd",p.listPriceVnd,"has_renewal",renewed.contains(m.id)?1:0);
    }
    Map<String,Object> filterFields(long member){
        var m=selected.get(member);if(m==null)return fields("plan_name",null,"plan_ends_at",null,"membership_status","NONE");
        String state=now.isBefore(m.startsAt)?"SCHEDULED":now.isBefore(m.endsAt)?"CURRENT":
                !renewed.contains(m.id)&&now.isBefore(renewalDeadline(m.endsAt))?"RENEWABLE":"EXPIRED";
        return fields("plan_name",plans.get(m.planId).name,"plan_ends_at",m.endsAt,"membership_status",state);
    }

    boolean hasRemaining(long member){return remaining.contains(member);}
    boolean hasPending(long member){return pending.contains(member);}
    boolean holdsPlan(long plan){
        return valid.stream().anyMatch(m->m.planId==plan && (m.endsAt.isAfter(now)
                || !renewed.contains(m.id)&&now.isBefore(renewalDeadline(m.endsAt))));
    }
    private static Map<String,Object> fields(Object... values){
        var row=new LinkedHashMap<String,Object>();
        for(int i=0;i<values.length;i+=2)row.put(values[i].toString(),values[i+1]);
        return row;
    }
}
