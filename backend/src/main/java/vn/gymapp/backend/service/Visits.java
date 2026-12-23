package vn.gymapp.backend.service;

import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import vn.gymapp.backend.data.Catalog;
import vn.gymapp.backend.data.Operations;
import static vn.gymapp.backend.data.Catalog.Resource.*;
import static vn.gymapp.backend.service.Inputs.*;

@Service
public class Visits {
    private final Access access;
    private final Directory directory;
    private final Catalog catalog;
    private final Operations operations;
    private final long debounceMillis;

    public Visits(Access access,Directory directory,Catalog catalog,Operations operations,
                  @Value("${GYM_NFC_DEBOUNCE_MS}") long debounceMillis) {
        this.access=access;
        this.directory=directory;
        this.catalog=catalog;
        this.operations=operations;
        this.debounceMillis=debounceMillis;
    }

    public record Prepared(long branch,boolean dayPass,Map<String,Object> values,Long supersedes) {
        public BigDecimal amount() { return new BigDecimal(values.get("paid_amount_vnd").toString()); }
        public BigDecimal credit() { return new BigDecimal(values.getOrDefault("credit_amount_vnd",0).toString()); }
    }

    public Map<String,Object> dayOffer(Access.User user) {
        access.sell(user);
        long branch=access.branch(user);
        var plan=operations.defaultDayPlan(branch);
        if(plan==null)throw Problem.conflict("Chưa có gói tập một ngày đang mở bán.");
        var shop=directory.find(BRANCH,branch,branch);
        return Map.of("plan_id",plan.get("id"),"plan_name",plan.get("name"),"amount_vnd",plan.get("list_price_vnd"),
                "visit_on",access.now().toLocalDate(),"payment_methods",Arrays.stream(shop.get("payment_methods").toString().split(","))
                    .filter(method->Set.of("CASH","TRANSFER").contains(method)).toList());
    }

    public String allocateDayCode(long branch) {
        var pool=operations.guestCodePool(branch,access.now());
        String prefix="GN"+branch+"-";long next=1;
        for(var row:pool) {
            String code=row.get("code").toString();
            try {next=Math.max(next,Long.parseLong(code.substring(prefix.length()))+1);}
            catch(NumberFormatException ignored) {continue;}
            if(!active(row.get("busy")))return code;
        }
        return prefix+"%06d".formatted(next);
    }

    public Prepared quote(Access.User user,String intent,Map<String,Object> form) {
        return switch(intent) {
            case "PURCHASE" -> {
                if(form.get("renewed_from_id")!=null || form.get("upgraded_from_id")!=null)
                    throw Problem.invalid("Yêu cầu mua gói mới không được có kỳ trước.");
                yield prepareMembership(user,form);
            }
            case "RENEW" -> {
                id(form,"renewed_from_id");
                yield prepareMembership(user,form);
            }
            case "UPGRADE" -> prepareUpgrade(user,form);
            case "DAY_PASS" -> prepareDayPass(user,form);
            default -> throw Problem.invalid("Loại đơn thanh toán không hợp lệ.");
        };
    }

    @Transactional(propagation=Propagation.REQUIRED,isolation=Isolation.READ_COMMITTED)
    public long redeem(Access.User user,String intent,Map<String,Object> form,BigDecimal expectedAmount,BigDecimal expectedCredit,LocalDateTime paidAt) {
        var prepared=quote(user,intent,form);
        if(prepared.amount().compareTo(expectedAmount)!=0 || prepared.credit().compareTo(expectedCredit)!=0)
            throw Problem.conflict("Giá gói đã thay đổi. Cần kiểm tra khoản thanh toán.");
        prepared.values().put("paid_at",paidAt);
        if(prepared.supersedes()!=null) {
            var now=datetime(prepared.values().get("starts_at"));
            catalog.update(MEMBERSHIP,prepared.branch(),prepared.supersedes(),Map.of("superseded_at",now));
            if(operations.overlappingMembership(prepared.branch(),id(form,"member_id"),now,datetime(prepared.values().get("ends_at"))))
                throw Problem.conflict("Còn kỳ tập khác trùng thời gian chuyển gói.");
        }
        return (long)catalog.create(prepared.dayPass()?DAY_PASS:MEMBERSHIP,prepared.branch(),prepared.values());
    }

    private Prepared prepareMembership(Access.User user,Map<String,Object> form) {
        long branch=directory.lockOperations(user,true);
        var now=access.now();
        long planId=id(form,"plan_id");
        long memberId=id(form,"member_id");
        var member=directory.find(MEMBER,branch,memberId);
        var plan=plan(branch,planId,"MEMBERSHIP");
        if(!active(member.get("is_active"))) throw Problem.conflict("Hội viên đã ngừng hoạt động.");
        if(form.get("renewed_from_id")==null && operations.remainingMembership(branch,memberId,now))
            throw Problem.conflict("Hội viên đã có gói đang dùng hoặc chờ hiệu lực. Hãy gia hạn hoặc chuyển gói.");
        var starts=now;
        Long renewed=null;
        if(form.get("renewed_from_id")!=null) {
            renewed=id(form,"renewed_from_id");
            var old=directory.find(MEMBERSHIP,branch,renewed);
            if(number(old,"member_id")!=memberId || number(old,"plan_id")!=planId || old.get("voided_at")!=null
                    || old.get("superseded_at")!=null)
                throw Problem.invalid("Gia hạn cần cùng hội viên, cùng gói và giao dịch cũ hợp lệ.");
            var end=datetime(old.get("ends_at"));
            if(!now.isBefore(MemberSnapshot.renewalDeadline(end))) throw Problem.conflict("Đã hết hạn gia hạn. Hãy mua gói mới.");
            if(end.isAfter(now)) starts=end;
        }
        LocalDateTime ends=starts.plusMonths(number(plan,"duration_value")).toLocalDate().plusDays(1).atStartOfDay();
        if(starts.toLocalTime().equals(LocalTime.MIDNIGHT)) ends=ends.minusDays(1);
        if(operations.overlappingMembership(branch,memberId,starts,ends))
            throw Problem.conflict("Hội viên đã có kỳ tập trùng thời gian.");
        var values=payment(form,plan,now);
        values.put("member_id",memberId);
        values.put("plan_id",planId);
        values.put("renewed_from_id",renewed);
        values.put("buyer_phone_key",access.phoneKey(branch,member.get("phone_e164").toString()));
        values.put("starts_at",starts);
        values.put("ends_at",ends);
        return new Prepared(branch,false,values,null);
    }

    private Prepared prepareUpgrade(Access.User user,Map<String,Object> form) {
        long branch=directory.lockOperations(user,true);
        var now=access.now();
        long memberId=id(form,"member_id");
        var member=directory.find(MEMBER,branch,memberId);
        if(!active(member.get("is_active"))) throw Problem.conflict("Hội viên đã ngừng hoạt động.");
        long oldId=id(form,"upgraded_from_id");
        var old=directory.find(MEMBERSHIP,branch,oldId);
        if(number(old,"member_id")!=memberId || old.get("voided_at")!=null || old.get("superseded_at")!=null
                || now.isBefore(datetime(old.get("starts_at"))) || !now.isBefore(datetime(old.get("ends_at"))))
            throw Problem.conflict("Chỉ chuyển được gói đang có hiệu lực của hội viên này.");
        if(operations.pendingMembership(branch,memberId,now))
            throw Problem.conflict("Hội viên đã trả tiền kỳ gia hạn đang chờ. Cần xử lý kỳ đó trước khi chuyển gói.");
        var target=plan(branch,id(form,"plan_id"),"MEMBERSHIP");
        var previousPlan=directory.find(PLAN,branch,number(old,"plan_id"));
        BigDecimal credit=new BigDecimal(old.get("paid_amount_vnd").toString())
                .add(new BigDecimal(old.get("credit_amount_vnd").toString()));
        BigDecimal price=new BigDecimal(target.get("list_price_vnd").toString());
        if(number(target,"id")==number(old,"plan_id") || price.compareTo(credit)<=0
                || price.compareTo(new BigDecimal(previousPlan.get("list_price_vnd").toString()))<=0)
            throw Problem.conflict("Chỉ được chuyển lên gói có giá cao hơn gói hiện tại.");
        var values=payment(form,target,now);
        values.put("paid_amount_vnd",price.subtract(credit));
        values.put("credit_amount_vnd",credit);
        values.put("upgraded_from_id",oldId);
        values.put("plan_id",number(target,"id"));
        values.put("member_id",memberId);
        values.put("buyer_phone_key",access.phoneKey(branch,member.get("phone_e164").toString()));
        values.put("starts_at",now);
        var ends=now.plusMonths(number(target,"duration_value")).toLocalDate().plusDays(1).atStartOfDay();
        if(now.toLocalTime().equals(LocalTime.MIDNIGHT)) ends=ends.minusDays(1);
        values.put("ends_at",ends);
        return new Prepared(branch,false,values,oldId);
    }

    private Prepared prepareDayPass(Access.User user,Map<String,Object> form) {
        long branch=directory.lockOperations(user,true);
        var now=access.now();
        long planId=id(form,"plan_id");
        var plan=plan(branch,planId,"DAY_PASS");
        String card=nfc(required(form,"nfc_uid"));
        var date=LocalDate.parse(required(form,"visit_on"));
        if(date.isBefore(now.toLocalDate())) throw Problem.invalid("Ngày tập phải từ hôm nay trở đi.");
        if(operations.cardTaken(branch,card,date)) throw Problem.conflict("Mã khách ngày đang được sử dụng.");
        var values=payment(form,plan,now);
        values.put("plan_id",planId);
        values.put("nfc_uid",card);
        values.put("visit_on",date);
        values.put("guest_phone_key",access.phoneKey(branch,phone(text(form,"phone"))));
        return new Prepared(branch,true,values,null);
    }

    private Map<String,Object> plan(long branch,long id,String kind) {
        var plan=directory.find(PLAN,branch,id);
        if(!kind.equals(plan.get("kind")) || !active(plan.get("is_active")))
            throw Problem.conflict("Gói hiện không nhận đăng ký theo loại này.");
        return plan;
    }

    private Map<String,Object> payment(Map<String,Object> form,Map<String,Object> plan,LocalDateTime now) {
        long branch=number(plan,"branch_id");
        var shop=directory.find(BRANCH,null,branch);
        String method=required(form,"payment_method");
        if(!Arrays.asList(shop.get("payment_methods").toString().split(",")).contains(method))
            throw Problem.invalid("Hình thức thanh toán chưa được bật.");
        var fields=new LinkedHashMap<String,Object>();
        fields.put("paid_at",now);
        fields.put("payment_method",method);
        fields.put("paid_amount_vnd",plan.get("list_price_vnd"));
        return fields;
    }

    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Map<String,Object> scan(Access.User user,String raw) {
        long branch=directory.lockOperations(user,false);
        if(raw==null || raw.isBlank()) throw Problem.invalid("Cần mã hội viên hoặc mã khách tập ngày.");
        String card=nfc(raw);
        if(user.tenantAdmin() && card.equals("NV"+user.id()))throw Problem.forbidden();
        if(user.coach() && !card.equals("NV"+user.id()))throw Problem.forbidden();
        Long memberId=null,staffId=null;
        Map<String,Object> person=null;
        if(card.matches("[0-9]+")) {
            try {memberId=Long.parseLong(card);card=memberId.toString();}
            catch(NumberFormatException e){throw Problem.invalid("Mã hội viên không hợp lệ.");}
            person=directory.find(MEMBER,branch,memberId);
        } else if(card.matches("NV[0-9]+")) {
            try {staffId=Long.parseLong(card.substring(2));card="NV"+staffId;}
            catch(NumberFormatException e){throw Problem.invalid("Mã nhân viên không hợp lệ.");}
            person=directory.find(STAFF,branch,staffId);
        }
        var now=access.now();
        var pass=memberId==null && staffId==null?operations.dayForCard(branch,card,now.toLocalDate()):null;
        var last=operations.identityVisit(branch,card,memberId,staffId,false);
        if(pass!=null && last!=null && number(last,"day_pass_id")!=number(pass,"id"))last=null;
        if(last!=null) {
            var lastTime=datetime(last.get("checked_out_at")==null?last.get("checked_in_at"):last.get("checked_out_at"));
            if(Duration.between(lastTime,now).toMillis()<debounceMillis)
                return Map.of("action","IGNORED","id",number(last,"id"),"message","Đã bỏ qua lần đọc lặp.");
        }
        var open=operations.identityVisit(branch,card,memberId,staffId,true);
        if(open!=null) {
            long id=number(open,"id");
            operations.checkout(branch,id,now);
            return Map.of("action","CHECK_OUT","id",id,"message","Checkout thành công.");
        }
        if(person!=null && !active(person.get("is_active")))throw Problem.conflict("Tài khoản đã ngừng hoạt động.");
        if(staffId!=null)return checkIn(branch,card,now,"staff_id",staffId);
        if(memberId!=null) {
            var visit=operations.currentMembership(branch,memberId,now);
            if(visit==null) throw Problem.conflict("Hội viên không có gói đang hiệu lực.");
            checkHours(branch,now,visit.get("access_windows").toString());
            return checkIn(branch,card,now,"membership_id",number(visit,"id"));
        }
        if(pass==null) throw Problem.missing("Không tìm thấy mã hoặc vé tập ngày hợp lệ.");
        if(pass.get("used")!=null) throw Problem.conflict("Bill ngày đã dùng. Cần bill mới để vào lại.");
        checkHours(branch,now,pass.get("access_windows").toString());
        return checkIn(branch,card,now,"day_pass_id",number(pass,"id"));
    }

    private Map<String,Object> checkIn(long branch,String card,LocalDateTime now,String link,long id) {
        Object visit=catalog.create(ATTENDANCE,branch,Map.of("nfc_uid",card,"checked_in_at",now,link,id));
        return Map.of("action","CHECK_IN","id",visit,"message","Check-in thành công.");
    }

    private void checkHours(long branch, LocalDateTime now,String windows) {
        var shop=directory.find(BRANCH,null,branch);
        var time=now.toLocalTime();
        if(!inside(time,time(shop.get("opens_at")),time(shop.get("closes_at"))))
            throw Problem.conflict("Ngoài giờ mở cửa.");
        if(windows.contains("ALL_DAY") || windows.contains("AM") && inside(time,LocalTime.of(5,0),LocalTime.of(7,0))
                || windows.contains("PM") && inside(time,LocalTime.of(18,0),LocalTime.of(21,0))) return;
        throw Problem.conflict("Ngoài khung giờ của gói.");
    }

    private boolean inside(LocalTime time,LocalTime from,LocalTime to) {
        return !time.isBefore(from) && time.isBefore(to);
    }
}
