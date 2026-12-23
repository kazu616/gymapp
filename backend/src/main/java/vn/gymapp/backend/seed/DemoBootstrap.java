package vn.gymapp.backend.seed;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import static vn.gymapp.backend.model.enums.Resource.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.enums.AccessWindow;
import vn.gymapp.backend.model.enums.DurationUnit;
import vn.gymapp.backend.model.enums.EquipmentStatus;
import vn.gymapp.backend.model.enums.PaymentMethod;
import vn.gymapp.backend.model.enums.PlanKind;
import vn.gymapp.backend.model.enums.StaffRole;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.catalog.CatalogDataService;
import vn.gymapp.backend.service.license.LicenseService;
import vn.gymapp.backend.service.dto.license.IssueLicenseCommand;
import vn.gymapp.backend.util.InputUtil;

@Component
@DependsOnDatabaseInitialization
public class DemoBootstrap implements ApplicationRunner {
    private final AccessService access;
    private final CatalogDataService catalog;
    private final DemoDataQueryService demoQueries;
    private final LicenseService licenses;
    private final String platformUser;
    private final String platformPassword;
    private final boolean demo;
    private final String demoPassword;
    private final String demoAdmin;
    private final String demoGym;
    private final String demoAdminPassword;
    private final DemoProfiles profiles;
    private final DemoOperatingCosts operatingCosts;
    private final boolean reseedCosts;

    public DemoBootstrap(
            AccessService access,
            CatalogDataService catalog,
            DemoDataQueryService demoQueries,
            LicenseService licenses,
            DemoProfiles profiles,
            DemoOperatingCosts operatingCosts,
            @Value("${GYM_PLATFORM_USER}") String platformUser,
            @Value("${GYM_PLATFORM_PASSWORD}") String platformPassword,
            @Value("${GYM_DEMO_ENABLED:false}") boolean demo,
            @Value("${GYM_DEMO_PASSWORD:}") String demoPassword,
            @Value("${GYM_DEMO_ADMIN_USER:admin}") String demoAdmin,
            @Value("${GYM_DEMO_GYM_NAME:CITIGYM}") String demoGym,
            @Value("${GYM_DEMO_ADMIN_PASSWORD:admin}") String demoAdminPassword,
            @Value("${GYM_DEMO_RESEED_COSTS:false}") boolean reseedCosts) {
        this.access = access;
        this.catalog = catalog;
        this.demoQueries = demoQueries;
        this.licenses = licenses;
        this.platformUser = platformUser;
        this.platformPassword = platformPassword;
        this.demo = demo;
        this.demoPassword = demoPassword;
        this.demoAdmin = demoAdmin;
        this.demoGym = demoGym;
        this.demoAdminPassword = demoAdminPassword;
        this.profiles = profiles;
        this.operatingCosts = operatingCosts;
        this.reseedCosts = reseedCosts;
    }

    @Override
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void run(ApplicationArguments args) {
        if(platformUser.isBlank()) throw Problem.invalid("Cần cấu hình tên đăng nhập platform.");
        Map<String, Object> existing = demoQueries.user(platformUser);
        if(existing==null) catalog.create(STAFF,null,Map.of("full_name","Quản trị nền tảng","role",StaffRole.PLATFORM_ADMIN.name(),
                "username",platformUser,"password_hash",demo?access.hashDemo(platformPassword):access.hash(platformPassword)));
        else if(!StaffRole.PLATFORM_ADMIN.name().equals(existing.get("role"))) throw Problem.conflict("Tên đăng nhập platform đã được dùng.");
        if(!demo) return;
        LocalDateTime now = access.now();
        if(demoAdmin.isBlank() || demoGym.isBlank()) throw Problem.invalid("Cần cấu hình tên tài khoản và phòng gym demo.");
        seedTenant("DEMO",demoGym,"citigym-owner",demoAdmin,"demo-","DEMO",0,new String[][]{
            {"Thành Thái","52 Thành Thái, Phường Hòa Hưng, Thành phố Hồ Chí Minh"},
            {"Phổ Quang","119 Phổ Quang, Phường Đức Nhuận, Thành phố Hồ Chí Minh"},
            {"Bến Vân Đồn","34-35 Bến Vân Đồn, Phường Xóm Chiếu, Thành phố Hồ Chí Minh"}
        },now);
        seedTenant("TIGER","TIGER GYM","tiger-owner","tiger-admin","tiger-","TIGER",3,new String[][]{
            {"Thủ Đức","Phường Thủ Đức, Thành phố Hồ Chí Minh"},
            {"Bình Thạnh","Phường Bình Thạnh, Thành phố Hồ Chí Minh"},
            {"Gò Vấp","Phường Gò Vấp, Thành phố Hồ Chí Minh"},
            {"Tân Phú","Phường Tân Phú, Thành phố Hồ Chí Minh"}
        },now);
    }

    private void seedTenant(String code,String gym,String ownerUsername,String managerBase,String staffBase,
            String branchCode,int profileBase,String[][] branches,LocalDateTime now) {
        Map<String, Object> owner = profiles.staff(600+profileBase,null,now.toLocalDate(),now.toLocalDate().minusYears(1));
        Map<String, Object> existing = demoQueries.tenant(code);
        long tenant=existing==null?(long)catalog.create(TENANT,null,Map.of("code",code,"legal_name",gym,
                "representative_name",owner.get("full_name"),"representative_phone",owner.get("phone"),
                "representative_email",owner.get("email"))):InputUtil.number(existing,"id");
        if(demoQueries.user(ownerUsername)==null) {
            owner.putAll(Map.of("tenant_id",tenant,"role",StaffRole.TENANT_ADMIN.name(),"username",ownerUsername,"password_hash",access.hashDemo(demoPassword)));
            catalog.create(STAFF,null,owner);
        }
        for(int index=0;index<branches.length;index++) {
            String codeValue=branchCode+"%02d".formatted(index+1);
            String manager=index==0?managerBase:managerBase+"-b"+(index+1);
            String staff=index==0?staffBase:staffBase+"b"+(index+1)+"-";
            Map<String, Object> existingBranch = demoQueries.branch(tenant,codeValue);
            if(existingBranch==null)
                seedBranch(tenant,codeValue,gym,branches[index][0],branches[index][1],profileBase+index,manager,staff,now);
            else if(reseedCosts)operatingCosts.seed(InputUtil.number(existingBranch,"id"),profileBase+index,manager,now);
        }
    }

    private void seedBranch(long tenant,String code,String gym,String name,String address,int index,
            String managerUsername,String staffPrefix,LocalDateTime now) {
        LocalDate today = now.toLocalDate();
        LocalDate opened = today.minusYears(1).minusDays(index*15L);
        int profileOffset=index*2000;
        int staffOffset=index*7;
        long branch=(long)catalog.create(BRANCH,null,Map.of("tenant_id",tenant,"code",code,"name",gym+" - "+name,
                "address",address,
                "opened_on",opened,"opens_at","05:00","closes_at","21:00","payment_methods","CASH,TRANSFER"));
        licenses.issue(branch, now, new IssueLicenseCommand(now.toLocalDate().atStartOfDay().toString(),
                now.plusYears(1).toString(), java.math.BigDecimal.valueOf(1_200_000 + index * 200_000), PaymentMethod.TRANSFER.name()));

        String password=access.hashDemo(demoPassword);
        Map<String, Object> manager = profiles.staff(staffOffset+1,null,today,opened);
        manager.putAll(Map.of("role",StaffRole.BRANCH_ADMIN.name(),"username",managerUsername,"monthly_salary_vnd",12_000_000,"password_hash",access.hashDemo(demoAdminPassword)));
        catalog.create(STAFF,branch,manager);
        long[] coaches=new long[4];
        for(int i=0;i<coaches.length;i++) {
            Map<String, Object> coach = profiles.staff(staffOffset+i+2,i<2,today,opened);
            coach.putAll(Map.of("role",StaffRole.PT.name(),"monthly_salary_vnd",8_000_000,
                    "username",staffPrefix+"pt"+(i+1),"password_hash",password));
            coaches[i]=(long)catalog.create(STAFF,branch,coach);
        }
        for(int i=0;i<2;i++) {
            Map<String, Object> attendant = profiles.staff(staffOffset+i+6,null,today,opened);
            attendant.putAll(Map.of("role",StaffRole.ATTENDANT.name(),
                "monthly_salary_vnd",5_000_000,"username",staffPrefix+"desk"+(i+1),"password_hash",password,
                "shift_starts_at",i==0?"05:00":"13:00","shift_ends_at",i==0?"13:00":"21:00"));
            catalog.create(STAFF,branch,attendant);
        }

        String[] names={"Tập luyện","Gửi đồ","Giữ xe","Xông hơi","Bể bơi"};
        ArrayList<Long> services = new ArrayList<Long>();
        for(int i=0;i<names.length;i++)
            services.add((long)catalog.create(SERVICE,branch,Map.of("code","DV"+(i+1),"name",names[i])));
        int[] months={1,1,3,6,12};
        int[] fees={60_000,350_000,900_000,1_650_000,3_000_000};
        for(int i=0;i<fees.length;i++) fees[i]=fees[i]*(100+index*10)/100;
        long[] plans=new long[months.length];
        for(int i=0;i<plans.length;i++) {
            plans[i]=(long)catalog.create(PLAN,branch,Map.of("code","GT"+i,"name",i==0?"Gói 1 ngày":i==4?"Gói 1 năm":"Gói "+months[i]+" tháng",
                    "kind",i==0?PlanKind.DAY_PASS.name():PlanKind.MEMBERSHIP.name(),"duration_value",months[i],"duration_unit",i==0?DurationUnit.DAY.name():DurationUnit.MONTH.name(),
                    "access_windows",i==2?AccessWindow.AM.name():i==3?AccessWindow.PM.name():AccessWindow.ALL_DAY.name(),"list_price_vnd",fees[i]));
            catalog.replaceServices(branch,plans[i],services.subList(0,i+1));
        }
        for(int i=0;i<2000;i++) {
            String phone="+8490%07d".formatted(profileOffset+i);
            Map<String, Object> person = profiles.member(profileOffset+i+1,today);
            person.putAll(Map.of("phone_e164",phone,"coach_staff_id",coaches[i%4]));
            long member=(long)catalog.create(MEMBER,branch,person);
            int plan=i<1000?1+i%4:1+i%3;
            LocalDateTime starts=i<1000?now.toLocalDate().minusDays(i%(28*months[plan])).atStartOfDay()
                    :now.toLocalDate().minusDays(36+i%(320-31*months[plan])).minusMonths(months[plan]-1).atStartOfDay();
            LocalDateTime ends = starts.plusMonths(months[plan]);
            byte[] phoneKey=access.phoneKey(branch,phone);
            if(i%8==0) catalog.create(DAY_PASS,branch,Map.of("plan_id",plans[0],"nfc_uid","VE"+(i+1),
                    "visit_on",starts.toLocalDate().minusDays(3),"paid_at",starts.minusDays(3),"paid_amount_vnd",fees[0],
                    "payment_method",PaymentMethod.CASH.name(),"guest_phone_key",phoneKey));
            LinkedHashMap<String, Object> fields = new LinkedHashMap<String,Object>();
            fields.put("plan_id",plans[plan]);
            fields.put("member_id",member);
            fields.put("buyer_phone_key",phoneKey);
            fields.put("starts_at",starts);
            fields.put("ends_at",ends);
            fields.put("paid_at",starts);
            fields.put("paid_amount_vnd",fees[plan]);
            fields.put("payment_method",PaymentMethod.TRANSFER.name());
            if(i%10==0 && i%8!=0 && starts.minusMonths(months[plan]).isAfter(now.minusYears(1))) {
                LinkedHashMap<String, Object> previous = new LinkedHashMap<>(fields);
                previous.put("starts_at",starts.minusMonths(months[plan]));
                previous.put("paid_at",starts.minusMonths(months[plan]));
                previous.put("ends_at",starts);
                fields.put("renewed_from_id",catalog.create(MEMBERSHIP,branch,previous));
            }
            long membership=(long)catalog.create(MEMBERSHIP,branch,fields);
            if(i%4==0 && starts.plusHours(6).isBefore(now)) catalog.create(ATTENDANCE,branch,Map.of("membership_id",membership,
                    "nfc_uid",Long.toString(member),"checked_in_at",starts.plusHours(6),"checked_out_at",starts.plusHours(7)));
            if(i%100==99)demoQueries.flushAndClear();
        }
        for(int i=1;i<=12;i++) {
            LocalDate month = now.toLocalDate().withDayOfMonth(1).minusMonths(i);
            catalog.create(DAY_PASS,branch,Map.of("plan_id",plans[0],"nfc_uid","LE"+i,"visit_on",month.plusDays(4),
                    "paid_at",month.plusDays(4).atTime(8,0),"paid_amount_vnd",fees[0],"payment_method",PaymentMethod.CASH.name()));
        }
        for(int i=1;i<=8;i++) {
            Map<String, Object> machine = profiles.equipment(i,opened);
            machine.putAll(Map.of("asset_code","M00"+i,"status",EquipmentStatus.ACTIVE.name()));
            long equipment=(long)catalog.create(EQUIPMENT,branch,machine);
            if(i%2==0) catalog.create(REPAIR,branch,Map.of("equipment_id",equipment,"started_at",now.minusMonths(i).minusDays(1),
                    "finished_at",now.minusMonths(i),"cost_vnd",350_000,"note","Bảo dưỡng định kỳ"));
        }
        operatingCosts.seed(branch,index,managerUsername,now);
        demoQueries.flushAndClear();
    }
}
