package vn.gymapp.backend.service.membership;

import java.time.*;
import java.util.*;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.*;
import vn.gymapp.backend.repository.*;
import vn.gymapp.backend.service.dto.attendance.EntryPass;
import vn.gymapp.backend.service.dto.membership.MembershipData;
import vn.gymapp.backend.service.dto.membership.MembershipHistoryItem;
import vn.gymapp.backend.service.dto.membership.PlanData;
import vn.gymapp.backend.service.mapper.MembershipMapper;

@Service
@Transactional(readOnly=true)
public class MembershipQueryService {
    private final EntityRepository entityRepository;
    private final MembershipRepository membershipRepository;
    private final PlanRepository planRepository;

    public MembershipQueryService(
            EntityRepository entityRepository,
            MembershipRepository membershipRepository,
            PlanRepository planRepository) {
        this.entityRepository = entityRepository;
        this.membershipRepository = membershipRepository;
        this.planRepository = planRepository;
    }

    public List<MembershipData> memberships(long branch) {
        return entityRepository.unwrap(membershipRepository.findByBranchId(branch), Membership.class)
                .stream().map(MembershipMapper::toMembershipData).toList();
    }

    public List<PlanData> plans(long branch) {
        return entityRepository.unwrap(planRepository.findByBranchId(branch), Plan.class)
                .stream().map(MembershipMapper::toPlanData).toList();
    }

    public List<MembershipHistoryItem> memberHistory(long branch, long member) {
        List<Membership> memberships = membershipRepository
                .findByBranchIdAndMemberIdOrderByStartsAtDescIdDesc(branch, member);
        return entityRepository.unwrap(memberships, Membership.class).stream()
                .map(period -> MembershipMapper.toHistory(period, entityRepository.get(Plan.class, period.planId).name))
                .toList();
    }

    public boolean overlappingMembership(long branch,long member,LocalDateTime starts,LocalDateTime ends){return membershipRepository.countOverlaps(branch, member, ends, starts)>0;}

    public EntryPass currentMembership(long branch,long member,LocalDateTime now){
        Membership m = entityRepository.unwrap(membershipRepository.currentMembership(branch, member, now, PageRequest.of(0, 1)).stream().findFirst().orElse(null), Membership.class);
        if (m == null) return null;
        return new EntryPass(m.id, entityRepository.get(Plan.class, m.planId).accessWindows, false);
    }

    public boolean remainingMembership(long branch,long member,LocalDateTime now){return membershipRepository.countRemaining(branch, member, now)>0;}

    public boolean pendingMembership(long branch,long member,LocalDateTime now){return membershipRepository.countScheduled(branch, member, now)>0;}
}
