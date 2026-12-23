package vn.gymapp.backend.seed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.BranchMonthCost;
import vn.gymapp.backend.model.entity.BranchMonthCostId;
import vn.gymapp.backend.repository.*;
import vn.gymapp.backend.repository.EntityRepository;
import vn.gymapp.backend.service.mapper.EntityMapper;

@Service
@Transactional(readOnly=true)
public class DemoDataQueryService {
    private final EntityRepository db;
    private final BranchRepository branchRepository;
    private final EquipmentRepository equipmentRepository;
    private final EquipmentRepairRepository equipmentRepairRepository;
    private final StaffAccountRepository staffAccountRepository;
    private final TenantRepository tenantRepository;

    public DemoDataQueryService(
            EntityRepository db,
            BranchRepository branchRepository,
            EquipmentRepository equipmentRepository,
            EquipmentRepairRepository equipmentRepairRepository,
            StaffAccountRepository staffAccountRepository,
            TenantRepository tenantRepository) {
        this.db = db;
        this.branchRepository = branchRepository;
        this.equipmentRepository = equipmentRepository;
        this.equipmentRepairRepository = equipmentRepairRepository;
        this.staffAccountRepository = staffAccountRepository;
        this.tenantRepository = tenantRepository;
    }

    public Map<String,Object> tenant(String code){return EntityMapper.values(tenantRepository.findByCode(code));}
    public Map<String,Object> user(String name){return EntityMapper.values(staffAccountRepository.findByUsername(name));}
    public Map<String,Object> branch(long tenant,String code){return EntityMapper.values(branchRepository.findByTenantIdAndCode(tenant, code));}
    public BigDecimal monthlyPayroll(long branch){
        BigDecimal value = staffAccountRepository.monthlyPayroll(branch);
        return value==null?BigDecimal.ZERO:value;
    }
    public Map<String,Object> cost(long branch,LocalDate month){return EntityMapper.values(db.get(BranchMonthCost.class,new BranchMonthCostId(branch,month)));}
    public Map<String,Object> firstActiveEquipment(long branch){return EntityMapper.values(equipmentRepository.firstActive(branch, PageRequest.of(0, 1)).stream().findFirst().orElse(null));}
    public boolean maintenanceRecorded(long branch,String note,LocalDateTime from,LocalDateTime to){
        return equipmentRepairRepository.countMaintenance(branch, note, from, to)>0;
    }
    @Transactional
    public void flushAndClear(){db.flushAndClear();}
}
