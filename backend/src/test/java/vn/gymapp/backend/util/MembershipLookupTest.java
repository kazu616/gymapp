package vn.gymapp.backend.util;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import vn.gymapp.backend.model.entity.Membership;
import vn.gymapp.backend.model.entity.Plan;
import vn.gymapp.backend.service.mapper.MembershipMapper;

class MembershipLookupTest {
    private final LocalDateTime now=LocalDateTime.parse("2026-12-22T12:00:00");

    private Membership period(long id,LocalDateTime start,LocalDateTime end) {
        Membership period = new Membership();
        period.id=id;
        period.memberId=1L;
        period.planId=1L;
        period.startsAt=start;
        period.endsAt=end;
        period.paidAmountVnd=new BigDecimal("350000");
        period.creditAmountVnd=BigDecimal.ZERO;
        return period;
    }

    private MembershipLookup membershipLookup(LocalDateTime at,Membership... periods) {
        Plan plan = new Plan();
        plan.id=1L;
        plan.name="Gói 1 tháng";
        plan.listPriceVnd=new BigDecimal("350000");
        return new MembershipLookup(List.of(periods).stream().map(MembershipMapper::toMembershipData).toList(),
                List.of(MembershipMapper.toPlanData(plan)), at);
    }

    @Test void currentPeriodWinsOverFutureAndExpiredPeriods() {
        Membership current = period(1,now.minusDays(10),now.plusDays(20));
        Membership future = period(2,now.plusDays(20),now.plusDays(50));
        Membership expired = period(3,now.minusDays(40),now.minusDays(10));
        MembershipLookup view = membershipLookup(now,future,expired,current);
        assertEquals(1L,view.plan(1).get("current_membership_id"));
        assertEquals("CURRENT",view.filterFields(1).get("membership_status"));
        assertTrue(view.hasRemaining(1));
        assertTrue(view.hasPending(1));
        assertTrue(view.holdsPlan(1));
    }

    @Test void selectionUsesEndThenIdRegardlessOfInputOrder() {
        Membership lower = period(1,now.minusDays(10),now.plusDays(20));
        Membership higher = period(2,lower.startsAt,lower.endsAt);
        Membership earlier = period(3,lower.startsAt,now.plusDays(10));
        assertEquals(2L,membershipLookup(now,lower,higher,earlier).plan(1).get("current_membership_id"));
        assertEquals(2L,membershipLookup(now,earlier,higher,lower).plan(1).get("current_membership_id"));
    }

    @Test void voidedAndSupersededPeriodsDoNotGrantOrReserveAccess() {
        Membership cancelled = period(1,now.minusDays(1),now.plusDays(20));
        cancelled.voidedAt=now;
        Membership replaced = period(2,now.plusDays(1),now.plusDays(30));
        replaced.supersededAt=now;
        MembershipLookup view = membershipLookup(now,cancelled,replaced);
        assertNull(view.plan(1));
        assertEquals("NONE",view.filterFields(1).get("membership_status"));
        assertFalse(view.hasRemaining(1));
        assertFalse(view.hasPending(1));
        assertFalse(view.holdsPlan(1));
    }

    @Test void futurePeriodReservesPlanAndBecomesCurrentAtItsStart() {
        Membership future = period(1,now.plusDays(1),now.plusDays(31));
        MembershipLookup view = membershipLookup(now,future);
        assertEquals("SCHEDULED",view.filterFields(1).get("membership_status"));
        assertTrue(view.hasPending(1));
        assertTrue(view.hasRemaining(1));
        assertTrue(view.holdsPlan(1));
        assertEquals("CURRENT",membershipLookup(future.startsAt,future).filterFields(1).get("membership_status"));
    }

    @Test void graceIncludesTheLastInstantButExcludesTheDeadline() {
        Membership ended = period(1,LocalDateTime.parse("2026-11-01T00:00:00"),LocalDateTime.parse("2026-12-01T00:00:00"));
        LocalDateTime deadline = LocalDateTime.parse("2026-12-04T00:00:00");
        assertEquals(deadline,MembershipLookup.renewalDeadline(ended.endsAt));
        MembershipLookup before = membershipLookup(deadline.minusNanos(1),ended);
        assertEquals("RENEWABLE",before.filterFields(1).get("membership_status"));
        assertTrue(before.holdsPlan(1));
        assertFalse(before.hasRemaining(1));
        MembershipLookup after = membershipLookup(deadline,ended);
        assertEquals("EXPIRED",after.filterFields(1).get("membership_status"));
        assertFalse(after.holdsPlan(1));
        assertEquals(LocalDateTime.parse("2026-12-05T00:00:00"),MembershipLookup.renewalDeadline(ended.endsAt.plusHours(12)));
    }

    @Test void voidedRenewalDoesNotConsumeRenewalEligibility() {
        Membership parent = period(1,now.minusMonths(1),now.minusHours(1));
        Membership child = period(2,now,now.plusMonths(1));
        child.renewedFromId=parent.id;
        child.voidedAt=now;
        MembershipLookup view = membershipLookup(now,parent,child);
        assertEquals(0,view.plan(1).get("has_renewal"));
        assertEquals("RENEWABLE",view.filterFields(1).get("membership_status"));
    }

    @Test void renewedPeriodRetainsCreditAndNumericApiFlag() {
        Membership parent = period(1,now.minusDays(10),now.plusDays(20));
        parent.creditAmountVnd=new BigDecimal("60000");
        Membership child = period(2,parent.endsAt,parent.endsAt.plusMonths(1));
        child.renewedFromId=parent.id;
        MembershipLookup view = membershipLookup(now,parent,child);
        assertEquals(1,view.plan(1).get("has_renewal"));
        assertEquals(new BigDecimal("410000"),view.plan(1).get("package_value_vnd"));
        assertTrue(view.hasPending(1));
    }
}
