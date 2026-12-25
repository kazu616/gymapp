package vn.gymapp.backend.service.membership;

import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import static vn.gymapp.backend.model.enums.Resource.*;
import static vn.gymapp.backend.util.CatalogValidationUtil.*;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.enums.MembershipStatus;
import vn.gymapp.backend.model.enums.StaffRole;
import vn.gymapp.backend.service.catalog.CatalogAccessService;
import vn.gymapp.backend.util.MembershipLookup;

@Service
public class MemberService {
    private final MembershipQueryService membershipQueries;
    private final CatalogAccessService catalogAccess;

    MemberService(
            MembershipQueryService membershipQueries,
            CatalogAccessService catalogAccess) {
        this.membershipQueries = membershipQueries;
        this.catalogAccess = catalogAccess;
    }

    public void validate(Long branch, Map<String, Object> merged, Map<String, Object> changes) {
        requiredFields(merged,"full_name","phone_e164");
        if (changes.get("cccd") instanceof String cccd && !cccd.matches("[0-9]{12}"))
            throw Problem.invalid("Số CCCD phải gồm đúng 12 chữ số.");
        if(changes.containsKey("phone_e164")) changes.put("phone_e164",phone(required(merged,"phone_e164")));
        if(merged.get("coach_staff_id")!=null) {
            Map<String, Object> coach = catalogAccess.find(STAFF,branch,id(merged,"coach_staff_id"));
            if(!StaffRole.PT.name().equals(coach.get("role")) || !active(coach.get("is_active"))) throw Problem.invalid("PT phải đang hoạt động.");
        }
    }

    public void coachView(Map<String,Object> row) {
        row.keySet().removeAll(Set.of("cccd","access_code","package_value_vnd","current_plan_price_vnd","has_renewal","can_buy","can_renew","can_upgrade"));
    }

    public MembershipLookup membershipLookup(long branch,LocalDateTime now) {
        return new MembershipLookup(membershipQueries.memberships(branch),membershipQueries.plans(branch),now);
    }

    public void memberPlan(MembershipLookup membershipLookup,Map<String,Object> row,LocalDateTime now) {
        long member=number(row,"id");
        Map<String, Object> plan = membershipLookup.plan(member);
        row.put("plan_name",null);
        row.put("plan_starts_at",null);
        row.put("plan_ends_at",null);
        row.put("membership_status",MembershipStatus.NONE.name());
        row.put("can_renew",false);
        row.put("can_buy",active(row.get("is_active")) && !membershipLookup.hasRemaining(member));
        row.put("can_upgrade",false);
        if(plan==null) return;
        row.putAll(plan);
        LocalDateTime starts = datetime(plan.get("plan_starts_at"));
        LocalDateTime ends = datetime(plan.get("plan_ends_at"));
        boolean renewed=active(plan.get("has_renewal"));
        row.putAll(membershipLookup.filterFields(member));
        row.put("can_renew",active(row.get("is_active")) && active(plan.get("plan_active")) && !renewed
                && now.isBefore(MembershipLookup.renewalDeadline(ends)));
        row.put("can_upgrade",active(row.get("is_active")) && !now.isBefore(starts) && now.isBefore(ends)
                && !membershipLookup.hasPending(member));
    }
}
