package vn.gymapp.backend.service.plan;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.*;
import java.util.*;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.*;
import vn.gymapp.backend.model.enums.PaymentStatus;
import vn.gymapp.backend.repository.*;
import vn.gymapp.backend.service.dto.attendance.DayCode;
import vn.gymapp.backend.service.dto.attendance.EntryPass;
import vn.gymapp.backend.service.dto.membership.PlanData;
import vn.gymapp.backend.service.mapper.MembershipMapper;

@Service
@Transactional(readOnly=true)
public class DayPassQueryService {
    private final EntityRepository entityRepository;
    private final ObjectMapper mapper;
    private final AttendanceRepository attendanceRepository;
    private final DayPassRepository dayPassRepository;
    private final PaymentOrderRepository paymentOrderRepository;
    private final PlanRepository planRepository;

    public DayPassQueryService(
            EntityRepository entityRepository,
            ObjectMapper mapper,
            AttendanceRepository attendanceRepository,
            DayPassRepository dayPassRepository,
            PaymentOrderRepository paymentOrderRepository,
            PlanRepository planRepository) {
        this.entityRepository = entityRepository;
        this.mapper = mapper;
        this.attendanceRepository = attendanceRepository;
        this.dayPassRepository = dayPassRepository;
        this.paymentOrderRepository = paymentOrderRepository;
        this.planRepository = planRepository;
    }

    public boolean cardTaken(long branch,String card,LocalDate today){
        return dayPassRepository.countReservedCards(branch, card, today)>0
                ||attendanceRepository.countByBranchIdAndNfcUidAndCheckedOutAtIsNull(branch, card)>0;
    }

    public PlanData defaultDayPlan(long branch) {
        return planRepository.defaultDayPlan(branch, PageRequest.of(0, 1)).stream().findFirst()
                .map(plan -> MembershipMapper.toPlanData(entityRepository.unwrap(plan, Plan.class))).orElse(null);
    }

    public List<DayCode> guestCodePool(long branch,LocalDateTime now){
        String prefix="GN"+branch+"-";HashSet<String> codes = new HashSet<String>();HashSet<String> busy = new HashSet<String>();
        HashSet<Long> checkedOut = new HashSet<>(attendanceRepository.checkedOutPassIds(branch, now.toLocalDate()));
        for(Attendance a:entityRepository.unwrap(attendanceRepository.findByBranchIdAndCheckedOutAtIsNull(branch), Attendance.class))busy.add(a.nfcUid);
        for(DayPass d:entityRepository.unwrap(dayPassRepository.findByBranchId(branch), DayPass.class)){
            if(d.nfcUid.startsWith(prefix))codes.add(d.nfcUid);
            if(d.visitOn.equals(now.toLocalDate())&&d.voidedAt==null&&!checkedOut.contains(d.id))busy.add(d.nfcUid);
        }
        for(PaymentOrder o:entityRepository.unwrap(paymentOrderRepository.dayOrders(branch), PaymentOrder.class))try{
            String code=mapper.readTree(o.requestPayload).path("nfc_uid").asText();if(code.startsWith(prefix))codes.add(code);
            if(o.status == PaymentStatus.PENDING&&o.expiresAt.isAfter(now))busy.add(code);
        }catch(java.io.IOException e){throw new IllegalStateException("Dữ liệu giữ mã không hợp lệ.",e);}
        return codes.stream().sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder())).map(code->new DayCode(code, busy.contains(code))).toList();
    }

    public EntryPass dayForCard(long branch,String card,LocalDate date){
        DayPass d = entityRepository.unwrap(dayPassRepository.findFirstByBranchIdAndNfcUidAndVisitOnAndVoidedAtIsNullOrderByIdDesc(branch, card, date), DayPass.class);
        if(d==null)return null;Attendance a = entityRepository.unwrap(attendanceRepository.findByDayPassId(d.id), Attendance.class);
        return new EntryPass(d.id, entityRepository.get(Plan.class, d.planId).accessWindows, a != null);
    }
}
