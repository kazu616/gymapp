package vn.gymapp.backend.service.attendance;

import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import static vn.gymapp.backend.model.enums.Resource.*;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.model.enums.AccessWindow;
import vn.gymapp.backend.model.enums.ScanAction;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.catalog.CatalogAccessService;
import vn.gymapp.backend.service.catalog.CatalogDataService;
import vn.gymapp.backend.service.dto.attendance.EntryPass;
import vn.gymapp.backend.service.dto.attendance.ScanResult;
import vn.gymapp.backend.service.dto.attendance.VisitData;
import vn.gymapp.backend.service.membership.MembershipQueryService;
import vn.gymapp.backend.service.plan.DayPassQueryService;

@Service
public class AttendanceService {
    private final AccessService access;
    private final CatalogAccessService catalogAccess;
    private final CatalogDataService catalog;
    private final MembershipQueryService membershipQueries;
    private final AttendanceRecordService attendanceRecords;
    private final DayPassQueryService dayPassQueries;
    private final long debounceMillis;

    public AttendanceService(
            AccessService access,
            CatalogAccessService catalogAccess,
            CatalogDataService catalog,
            MembershipQueryService membershipQueries,
            AttendanceRecordService attendanceRecords,
            DayPassQueryService dayPassQueries,
            @Value("${GYM_NFC_DEBOUNCE_MS}") long debounceMillis) {
        this.access = access;
        this.catalogAccess = catalogAccess;
        this.catalog = catalog;
        this.membershipQueries = membershipQueries;
        this.attendanceRecords = attendanceRecords;
        this.dayPassQueries = dayPassQueries;
        this.debounceMillis = debounceMillis;
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public ScanResult scan(SessionUser user,String raw) {
        long branch=catalogAccess.lockOperations(user,false);
        if(raw==null || raw.isBlank()) throw Problem.invalid("Cần mã hội viên hoặc mã khách tập ngày.");
        String card=nfc(raw);
        if(user.tenantAdmin() && card.equals("NV"+user.id()))throw Problem.forbidden();
        if(user.coach() && !card.equals("NV"+user.id()))throw Problem.forbidden();
        Long memberId=null,staffId=null;
        Map<String,Object> person=null;
        if(card.matches("[0-9]+")) {
            try {memberId=Long.parseLong(card);card=memberId.toString();}
            catch(NumberFormatException e){throw Problem.invalid("Mã hội viên không hợp lệ.");}
            person=catalogAccess.find(MEMBER,branch,memberId);
        } else if(card.matches("NV[0-9]+")) {
            try {staffId=Long.parseLong(card.substring(2));card="NV"+staffId;}
            catch(NumberFormatException e){throw Problem.invalid("Mã nhân viên không hợp lệ.");}
            person=catalogAccess.find(STAFF,branch,staffId);
        }
        LocalDateTime now = access.now();
        EntryPass pass = memberId==null && staffId==null?dayPassQueries.dayForCard(branch,card,now.toLocalDate()):null;
        VisitData last = attendanceRecords.identityVisit(branch,card,memberId,staffId,false);
        if(pass!=null && last!=null && !java.util.Objects.equals(last.dayPassId(), pass.id()))last=null;
        if(last!=null) {
            LocalDateTime lastTime = last.checkedOutAt() == null ? last.checkedInAt() : last.checkedOutAt();
            if(Duration.between(lastTime,now).toMillis()<debounceMillis)
                return new ScanResult(ScanAction.IGNORED, last.id(), "Đã bỏ qua lần đọc lặp.");
        }
        VisitData open = attendanceRecords.identityVisit(branch,card,memberId,staffId,true);
        if(open!=null) {
            long id=open.id();
            attendanceRecords.checkout(branch,id,now);
            return new ScanResult(ScanAction.CHECK_OUT, id, "Checkout thành công.");
        }
        if(person!=null && !active(person.get("is_active")))throw Problem.conflict("Tài khoản đã ngừng hoạt động.");
        if(staffId!=null)return checkIn(branch,card,now,"staff_id",staffId);
        if(memberId!=null) {
            EntryPass visit = membershipQueries.currentMembership(branch,memberId,now);
            if(visit==null) throw Problem.conflict("Hội viên không có gói đang hiệu lực.");
            checkHours(branch,now,visit.accessWindows());
            return checkIn(branch,card,now,"membership_id",visit.id());
        }
        if(pass==null) throw Problem.missing("Không tìm thấy mã hoặc vé tập ngày hợp lệ.");
        if(pass.used()) throw Problem.conflict("Bill ngày đã dùng. Cần bill mới để vào lại.");
        checkHours(branch,now,pass.accessWindows());
        return checkIn(branch,card,now,"day_pass_id",pass.id());
    }

    private ScanResult checkIn(long branch,String card,LocalDateTime now,String link,long id) {
        Object visit=catalog.create(ATTENDANCE,branch,Map.of("nfc_uid",card,"checked_in_at",now,link,id));
        return new ScanResult(ScanAction.CHECK_IN, (Long) visit, "Check-in thành công.");
    }

    private void checkHours(long branch, LocalDateTime now,String windows) {
        Map<String, Object> shop = catalogAccess.find(BRANCH,null,branch);
        LocalTime time = now.toLocalTime();
        if(!inside(time,time(shop.get("opens_at")),time(shop.get("closes_at"))))
            throw Problem.conflict("Ngoài giờ mở cửa.");
        if(windows.contains(AccessWindow.ALL_DAY.name()) || windows.contains(AccessWindow.AM.name()) && inside(time,LocalTime.of(5,0),LocalTime.of(7,0))
                || windows.contains(AccessWindow.PM.name()) && inside(time,LocalTime.of(18,0),LocalTime.of(21,0))) return;
        throw Problem.conflict("Ngoài khung giờ của gói.");
    }

    private boolean inside(LocalTime time,LocalTime from,LocalTime to) {
        return !time.isBefore(from) && time.isBefore(to);
    }
}
