package vn.gymapp.backend.service.mapper;

import vn.gymapp.backend.model.entity.Membership;
import vn.gymapp.backend.model.entity.Plan;
import vn.gymapp.backend.service.dto.membership.MembershipData;
import vn.gymapp.backend.service.dto.membership.MembershipHistoryItem;
import vn.gymapp.backend.service.dto.membership.PlanData;

public final class MembershipMapper {
    private MembershipMapper() {}

    public static PlanData toPlanData(Plan plan) {
        return new PlanData(plan.id, plan.name, plan.isActive, plan.listPriceVnd);
    }

    public static MembershipData toMembershipData(Membership membership) {
        return new MembershipData(
                membership.id,
                membership.memberId,
                membership.planId,
                membership.renewedFromId,
                membership.startsAt,
                membership.endsAt,
                membership.paidAt,
                membership.voidedAt,
                membership.supersededAt,
                membership.paidAmountVnd,
                membership.creditAmountVnd);
    }

    public static MembershipHistoryItem toHistory(Membership membership, String planName) {
        return new MembershipHistoryItem(membership.id, planName, membership.startsAt,
                membership.endsAt, membership.paidAt, membership.paidAmountVnd,
                membership.paymentMethod, membership.renewedFromId, membership.voidedAt,
                membership.upgradedFromId, membership.creditAmountVnd, membership.supersededAt);
    }
}
