package vn.gymapp.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import vn.gymapp.backend.data.entity.Membership;
import vn.gymapp.backend.data.entity.Plan;
import static org.junit.jupiter.api.Assertions.*;

class MemberSnapshotTest {
    private final LocalDateTime now=LocalDateTime.parse("2026-12-22T12:00:00");

    private Membership period(long id,LocalDateTime start,LocalDateTime end) {
        var period=new Membership();
        period.id=id;
        period.memberId=1L;
        period.planId=1L;
        period.startsAt=start;
        period.endsAt=end;
        period.paidAmountVnd=new BigDecimal("350000");
        period.creditAmountVnd=BigDecimal.ZERO;
        return period;
    }

    private MemberSnapshot snapshot(LocalDateTime at,Membership... periods) {
        var plan=new Plan();
        plan.id=1L;
        plan.name="Gói 1 tháng";
        plan.listPriceVnd=new BigDecimal("350000");
        return new MemberSnapshot(List.of(periods),List.of(plan),at);
    }

    @Test void currentPeriodWinsOverFutureAndExpiredPeriods() {
        var current=period(1,now.minusDays(10),now.plusDays(20));
        var future=period(2,now.plusDays(20),now.plusDays(50));
        var expired=period(3,now.minusDays(40),now.minusDays(10));
        var view=snapshot(now,future,expired,current);
        assertEquals(1L,view.plan(1).get("current_membership_id"));
        assertEquals("CURRENT",view.filterFields(1).get("membership_status"));
        assertTrue(view.hasRemaining(1));
        assertTrue(view.hasPending(1));
        assertTrue(view.holdsPlan(1));
    }

    @Test void selectionUsesEndThenIdRegardlessOfInputOrder() {
        var lower=period(1,now.minusDays(10),now.plusDays(20));
        var higher=period(2,lower.startsAt,lower.endsAt);
        var earlier=period(3,lower.startsAt,now.plusDays(10));
        assertEquals(2L,snapshot(now,lower,higher,earlier).plan(1).get("current_membership_id"));
        assertEquals(2L,snapshot(now,earlier,higher,lower).plan(1).get("current_membership_id"));
    }

    @Test void voidedAndSupersededPeriodsDoNotGrantOrReserveAccess() {
        var cancelled=period(1,now.minusDays(1),now.plusDays(20));
        cancelled.voidedAt=now;
        var replaced=period(2,now.plusDays(1),now.plusDays(30));
        replaced.supersededAt=now;
        var view=snapshot(now,cancelled,replaced);
        assertNull(view.plan(1));
        assertEquals("NONE",view.filterFields(1).get("membership_status"));
        assertFalse(view.hasRemaining(1));
        assertFalse(view.hasPending(1));
        assertFalse(view.holdsPlan(1));
    }

    @Test void futurePeriodReservesPlanAndBecomesCurrentAtItsStart() {
        var future=period(1,now.plusDays(1),now.plusDays(31));
        var view=snapshot(now,future);
        assertEquals("SCHEDULED",view.filterFields(1).get("membership_status"));
        assertTrue(view.hasPending(1));
        assertTrue(view.hasRemaining(1));
        assertTrue(view.holdsPlan(1));
        assertEquals("CURRENT",snapshot(future.startsAt,future).filterFields(1).get("membership_status"));
    }

    @Test void graceIncludesTheLastInstantButExcludesTheDeadline() {
        var ended=period(1,LocalDateTime.parse("2026-11-01T00:00:00"),LocalDateTime.parse("2026-12-01T00:00:00"));
        var deadline=LocalDateTime.parse("2026-12-04T00:00:00");
        assertEquals(deadline,MemberSnapshot.renewalDeadline(ended.endsAt));
        var before=snapshot(deadline.minusNanos(1),ended);
        assertEquals("RENEWABLE",before.filterFields(1).get("membership_status"));
        assertTrue(before.holdsPlan(1));
        assertFalse(before.hasRemaining(1));
        var after=snapshot(deadline,ended);
        assertEquals("EXPIRED",after.filterFields(1).get("membership_status"));
        assertFalse(after.holdsPlan(1));
        assertEquals(LocalDateTime.parse("2026-12-05T00:00:00"),MemberSnapshot.renewalDeadline(ended.endsAt.plusHours(12)));
    }

    @Test void voidedRenewalDoesNotConsumeRenewalEligibility() {
        var parent=period(1,now.minusMonths(1),now.minusHours(1));
        var child=period(2,now,now.plusMonths(1));
        child.renewedFromId=parent.id;
        child.voidedAt=now;
        var view=snapshot(now,parent,child);
        assertEquals(0,view.plan(1).get("has_renewal"));
        assertEquals("RENEWABLE",view.filterFields(1).get("membership_status"));
    }

    @Test void renewedPeriodRetainsCreditAndNumericApiFlag() {
        var parent=period(1,now.minusDays(10),now.plusDays(20));
        parent.creditAmountVnd=new BigDecimal("60000");
        var child=period(2,parent.endsAt,parent.endsAt.plusMonths(1));
        child.renewedFromId=parent.id;
        var view=snapshot(now,parent,child);
        assertEquals(1,view.plan(1).get("has_renewal"));
        assertEquals(new BigDecimal("410000"),view.plan(1).get("package_value_vnd"));
        assertTrue(view.hasPending(1));
    }
}
