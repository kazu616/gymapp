package vn.gymapp.backend.service.plan;

import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.*;
import vn.gymapp.backend.repository.*;

@Service
@Transactional(readOnly=true)
public class PlanUsageService {
    private final AttendanceRepository attendanceRepository;
    private final DayPassRepository dayPassRepository;
    private final MembershipRepository membershipRepository;
    private final PaymentOrderRepository paymentOrderRepository;
    private final PlanServiceRepository planServiceRepository;

    public PlanUsageService(
            AttendanceRepository attendanceRepository,
            DayPassRepository dayPassRepository,
            MembershipRepository membershipRepository,
            PaymentOrderRepository paymentOrderRepository,
            PlanServiceRepository planServiceRepository) {
        this.attendanceRepository = attendanceRepository;
        this.dayPassRepository = dayPassRepository;
        this.membershipRepository = membershipRepository;
        this.paymentOrderRepository = paymentOrderRepository;
        this.planServiceRepository = planServiceRepository;
    }

    public boolean planUsed(long branch,long plan,LocalDateTime now){
        return membershipRepository.countByBranchIdAndPlanId(branch, plan)>0
            ||dayPassRepository.countByBranchIdAndPlanId(branch, plan)>0||pendingOrders(branch,plan,now);
    }

    private boolean pendingOrders(long branch,long plan,LocalDateTime now){return paymentOrderRepository.countPendingForPlan(branch, plan, now)>0;}

    public boolean planHasPendingUsage(long branch,long plan,LocalDateTime now,boolean canUseToday){
        if(dayPassRepository.countUnusedPasses(branch, plan, now.toLocalDate(), canUseToday)>0)return true;
        return pendingOrders(branch,plan,now)||attendanceRepository.countOpenForPlan(branch, plan)>0;
    }

    public boolean serviceInActivePlan(long branch,long service){return planServiceRepository.countActivePlans(branch, service)>0;}
}
