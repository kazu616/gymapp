package vn.gymapp.backend.data;

import java.util.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.data.entity.Tenant;
import vn.gymapp.backend.data.entity.StaffAccount;
import vn.gymapp.backend.data.entity.Branch;
import vn.gymapp.backend.data.entity.BranchMonthCost;
import vn.gymapp.backend.data.entity.BranchMonthCostId;
import vn.gymapp.backend.data.entity.Equipment;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Repository
@Transactional(readOnly=true)
public class SeedData {
    private final EntityAccess db;
    public SeedData(EntityAccess db){this.db=db;}
    public Map<String,Object> tenant(String code){return db.row(db.first(Tenant.class,"from Tenant t where t.code=?1",code));}
    public Map<String,Object> user(String name){return db.row(db.first(StaffAccount.class,"from StaffAccount s where s.username=?1",name));}
    public Map<String,Object> branch(long tenant,String code){return db.row(db.first(Branch.class,"from Branch b where b.tenantId=?1 and b.code=?2",tenant,code));}
    public BigDecimal monthlyPayroll(long branch){
        var value=db.first(BigDecimal.class,"select coalesce(sum(s.monthlySalaryVnd),0) from StaffAccount s where s.branchId=?1 and s.isActive=true",branch);
        return value==null?BigDecimal.ZERO:value;
    }
    public Map<String,Object> cost(long branch,LocalDate month){return db.row(db.get(BranchMonthCost.class,new BranchMonthCostId(branch,month)));}
    public Map<String,Object> firstActiveEquipment(long branch){return db.row(db.first(Equipment.class,"from Equipment e where e.branchId=?1 and e.status='ACTIVE' order by e.assetCode,e.id",branch));}
    public boolean maintenanceRecorded(long branch,String note,LocalDateTime from,LocalDateTime to){
        return db.count("select count(r) from EquipmentRepair r where r.branchId=?1 and r.note=?2 and r.finishedAt>=?3 and r.finishedAt<?4",branch,note,from,to)>0;
    }
    @Transactional
    public void flushAndClear(){db.flushAndClear();}
}
