package vn.gymapp.backend.service.plan;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import static vn.gymapp.backend.model.enums.Resource.*;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.model.enums.PaymentIntent;
import vn.gymapp.backend.model.enums.PaymentMethod;
import vn.gymapp.backend.model.enums.PlanKind;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.catalog.CatalogAccessService;
import vn.gymapp.backend.service.catalog.CatalogDataService;
import vn.gymapp.backend.service.dto.attendance.DayCode;
import vn.gymapp.backend.service.dto.membership.PlanData;
import vn.gymapp.backend.service.dto.payment.DayOffer;
import vn.gymapp.backend.service.dto.payment.PaymentQuote;
import vn.gymapp.backend.service.membership.MembershipQueryService;
import vn.gymapp.backend.util.MembershipLookup;

@Service
public class PlanSaleService {
    private final AccessService access;
    private final CatalogAccessService catalogAccess;
    private final CatalogDataService catalog;
    private final MembershipQueryService membershipQueries;
    private final DayPassQueryService dayPassQueries;

    public PlanSaleService(
            AccessService access,
            CatalogAccessService catalogAccess,
            CatalogDataService catalog,
            MembershipQueryService membershipQueries,
            DayPassQueryService dayPassQueries) {
        this.access = access;
        this.catalogAccess = catalogAccess;
        this.catalog = catalog;
        this.membershipQueries = membershipQueries;
        this.dayPassQueries = dayPassQueries;
    }

    public DayOffer dayOffer(SessionUser user) {
        access.sell(user);
        long branch=access.branch(user);
        PlanData plan = dayPassQueries.defaultDayPlan(branch);
        if(plan==null)throw Problem.conflict("Chưa có gói tập một ngày đang mở bán.");
        Map<String, Object> shop = catalogAccess.find(BRANCH,branch,branch);
        return new DayOffer(plan.id(), plan.name(), plan.listPriceVnd(),
                access.now().toLocalDate(), Arrays.stream(shop.get("payment_methods").toString().split(","))
                    .filter(method->Set.of(PaymentMethod.CASH.name(),PaymentMethod.TRANSFER.name()).contains(method)).toList());
    }

    public String allocateDayCode(long branch) {
        List<DayCode> pool = dayPassQueries.guestCodePool(branch,access.now());
        String prefix="GN"+branch+"-";long next=1;
        for (DayCode row : pool) {
            String code = row.code();
            try {next=Math.max(next,Long.parseLong(code.substring(prefix.length()))+1);}
            catch(NumberFormatException ignored) {continue;}
            if(!row.busy())return code;
        }
        return prefix+"%06d".formatted(next);
    }

    public PaymentQuote quote(SessionUser user,PaymentIntent intent,Map<String,Object> form) {
        return switch(intent) {
            case PURCHASE -> {
                if(form.get("renewed_from_id")!=null || form.get("upgraded_from_id")!=null)
                    throw Problem.invalid("Yêu cầu mua gói mới không được có kỳ trước.");
                yield prepareMembership(user,form);
            }
            case RENEW -> {
                id(form,"renewed_from_id");
                yield prepareMembership(user,form);
            }
            case UPGRADE -> prepareUpgrade(user,form);
            case DAY_PASS -> prepareDayPass(user,form);
        };
    }

    @Transactional(propagation=Propagation.REQUIRED,isolation=Isolation.READ_COMMITTED)
    public long redeem(SessionUser user,PaymentIntent intent,Map<String,Object> form,BigDecimal expectedAmount,BigDecimal expectedCredit,LocalDateTime paidAt) {
        PaymentQuote prepared = quote(user,intent,form);
        if(prepared.amount().compareTo(expectedAmount)!=0 || prepared.credit().compareTo(expectedCredit)!=0)
            throw Problem.conflict("Giá gói đã thay đổi. Cần kiểm tra khoản thanh toán.");
        prepared.values().put("paid_at",paidAt);
        if(prepared.supersedes()!=null) {
            LocalDateTime now = datetime(prepared.values().get("starts_at"));
            catalog.update(MEMBERSHIP,prepared.branch(),prepared.supersedes(),Map.of("superseded_at",now));
            if(membershipQueries.overlappingMembership(prepared.branch(),id(form,"member_id"),now,datetime(prepared.values().get("ends_at"))))
                throw Problem.conflict("Còn kỳ tập khác trùng thời gian chuyển gói.");
        }
        return (long)catalog.create(prepared.dayPass()?DAY_PASS:MEMBERSHIP,prepared.branch(),prepared.values());
    }

    private PaymentQuote prepareMembership(SessionUser user,Map<String,Object> form) {
        long branch=catalogAccess.lockOperations(user,true);
        LocalDateTime now = access.now();
        long planId=id(form,"plan_id");
        long memberId=id(form,"member_id");
        Map<String, Object> member = catalogAccess.find(MEMBER,branch,memberId);
        Map<String, Object> plan = plan(branch,planId,PlanKind.MEMBERSHIP);
        if(!active(member.get("is_active"))) throw Problem.conflict("Hội viên đã ngừng hoạt động.");
        if(form.get("renewed_from_id")==null && membershipQueries.remainingMembership(branch,memberId,now))
            throw Problem.conflict("Hội viên đã có gói đang dùng hoặc chờ hiệu lực. Hãy gia hạn hoặc chuyển gói.");
        LocalDateTime starts = now;
        Long renewed=null;
        if(form.get("renewed_from_id")!=null) {
            renewed=id(form,"renewed_from_id");
            Map<String, Object> old = catalogAccess.find(MEMBERSHIP,branch,renewed);
            if(number(old,"member_id")!=memberId || number(old,"plan_id")!=planId || old.get("voided_at")!=null
                    || old.get("superseded_at")!=null)
                throw Problem.invalid("Gia hạn cần cùng hội viên, cùng gói và giao dịch cũ hợp lệ.");
            LocalDateTime end = datetime(old.get("ends_at"));
            if(!now.isBefore(MembershipLookup.renewalDeadline(end))) throw Problem.conflict("Đã hết hạn gia hạn. Hãy mua gói mới.");
            if(end.isAfter(now)) starts=end;
        }
        LocalDateTime ends=starts.plusMonths(number(plan,"duration_value")).toLocalDate().plusDays(1).atStartOfDay();
        if(starts.toLocalTime().equals(LocalTime.MIDNIGHT)) ends=ends.minusDays(1);
        if(membershipQueries.overlappingMembership(branch,memberId,starts,ends))
            throw Problem.conflict("Hội viên đã có kỳ tập trùng thời gian.");
        Map<String, Object> values = payment(form,plan,now);
        values.put("member_id",memberId);
        values.put("plan_id",planId);
        values.put("renewed_from_id",renewed);
        values.put("buyer_phone_key",access.phoneKey(branch,member.get("phone_e164").toString()));
        values.put("starts_at",starts);
        values.put("ends_at",ends);
        return new PaymentQuote(branch,false,values,null);
    }

    private PaymentQuote prepareUpgrade(SessionUser user,Map<String,Object> form) {
        long branch=catalogAccess.lockOperations(user,true);
        LocalDateTime now = access.now();
        long memberId=id(form,"member_id");
        Map<String, Object> member = catalogAccess.find(MEMBER,branch,memberId);
        if(!active(member.get("is_active"))) throw Problem.conflict("Hội viên đã ngừng hoạt động.");
        long oldId=id(form,"upgraded_from_id");
        Map<String, Object> old = catalogAccess.find(MEMBERSHIP,branch,oldId);
        if(number(old,"member_id")!=memberId || old.get("voided_at")!=null || old.get("superseded_at")!=null
                || now.isBefore(datetime(old.get("starts_at"))) || !now.isBefore(datetime(old.get("ends_at"))))
            throw Problem.conflict("Chỉ chuyển được gói đang có hiệu lực của hội viên này.");
        if(membershipQueries.pendingMembership(branch,memberId,now))
            throw Problem.conflict("Hội viên đã trả tiền kỳ gia hạn đang chờ. Cần xử lý kỳ đó trước khi chuyển gói.");
        Map<String, Object> target = plan(branch,id(form,"plan_id"),PlanKind.MEMBERSHIP);
        Map<String, Object> previousPlan = catalogAccess.find(PLAN,branch,number(old,"plan_id"));
        BigDecimal credit=new BigDecimal(old.get("paid_amount_vnd").toString())
                .add(new BigDecimal(old.get("credit_amount_vnd").toString()));
        BigDecimal price=new BigDecimal(target.get("list_price_vnd").toString());
        if(number(target,"id")==number(old,"plan_id") || price.compareTo(credit)<=0
                || price.compareTo(new BigDecimal(previousPlan.get("list_price_vnd").toString()))<=0)
            throw Problem.conflict("Chỉ được chuyển lên gói có giá cao hơn gói hiện tại.");
        Map<String, Object> values = payment(form,target,now);
        values.put("paid_amount_vnd",price.subtract(credit));
        values.put("credit_amount_vnd",credit);
        values.put("upgraded_from_id",oldId);
        values.put("plan_id",number(target,"id"));
        values.put("member_id",memberId);
        values.put("buyer_phone_key",access.phoneKey(branch,member.get("phone_e164").toString()));
        values.put("starts_at",now);
        LocalDateTime ends = now.plusMonths(number(target,"duration_value")).toLocalDate().plusDays(1).atStartOfDay();
        if(now.toLocalTime().equals(LocalTime.MIDNIGHT)) ends=ends.minusDays(1);
        values.put("ends_at",ends);
        return new PaymentQuote(branch,false,values,oldId);
    }

    private PaymentQuote prepareDayPass(SessionUser user,Map<String,Object> form) {
        long branch=catalogAccess.lockOperations(user,true);
        LocalDateTime now = access.now();
        long planId=id(form,"plan_id");
        Map<String, Object> plan = plan(branch,planId,PlanKind.DAY_PASS);
        String card=nfc(required(form,"nfc_uid"));
        LocalDate date = LocalDate.parse(required(form,"visit_on"));
        if(date.isBefore(now.toLocalDate())) throw Problem.invalid("Ngày tập phải từ hôm nay trở đi.");
        if(dayPassQueries.cardTaken(branch,card,date)) throw Problem.conflict("Mã khách ngày đang được sử dụng.");
        Map<String, Object> values = payment(form,plan,now);
        values.put("plan_id",planId);
        values.put("nfc_uid",card);
        values.put("visit_on",date);
        values.put("guest_phone_key",access.phoneKey(branch,phone(text(form,"phone"))));
        return new PaymentQuote(branch,true,values,null);
    }

    private Map<String,Object> plan(long branch,long id,PlanKind kind) {
        Map<String, Object> plan = catalogAccess.find(PLAN,branch,id);
        if(!kind.name().equals(plan.get("kind")) || !active(plan.get("is_active")))
            throw Problem.conflict("Gói hiện không nhận đăng ký theo loại này.");
        return plan;
    }

    private Map<String,Object> payment(Map<String,Object> form,Map<String,Object> plan,LocalDateTime now) {
        long branch=number(plan,"branch_id");
        Map<String, Object> shop = catalogAccess.find(BRANCH,null,branch);
        String method=required(form,"payment_method");
        if(!Arrays.asList(shop.get("payment_methods").toString().split(",")).contains(method))
            throw Problem.invalid("Hình thức thanh toán chưa được bật.");
        LinkedHashMap<String, Object> fields = new LinkedHashMap<String,Object>();
        fields.put("paid_at",now);
        fields.put("payment_method",method);
        fields.put("paid_amount_vnd",plan.get("list_price_vnd"));
        return fields;
    }

}
