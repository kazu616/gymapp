package vn.gymapp.backend.service.equipment;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.*;
import vn.gymapp.backend.repository.*;
import vn.gymapp.backend.service.dto.report.EquipmentSummary;

@Service
@Transactional(readOnly=true)
public class EquipmentQueryService {
    private final EntityRepository entityRepository;
    private final EquipmentRepository equipmentRepository;
    private final EquipmentRepairRepository equipmentRepairRepository;

    public EquipmentQueryService(
            EntityRepository entityRepository,
            EquipmentRepository equipmentRepository,
            EquipmentRepairRepository equipmentRepairRepository) {
        this.entityRepository = entityRepository;
        this.equipmentRepository = equipmentRepository;
        this.equipmentRepairRepository = equipmentRepairRepository;
    }

    public boolean openRepair(long branch,long equipment,long excluded){return equipmentRepairRepository.countOpenRepairs(branch, equipment, excluded)>0;}

    public List<EquipmentSummary> equipmentQuantity(long branch) {
        record EquipmentKey(String name, String modelName, String status) {}
        Map<EquipmentKey, EquipmentSummary> groups = new LinkedHashMap<>();
        List<Equipment> machines = equipmentRepository.findByBranchIdOrderByNameAscStatusAsc(branch);
        for (Equipment machine : entityRepository.unwrap(machines, Equipment.class)) {
            EquipmentKey key = new EquipmentKey(machine.name, machine.modelName, machine.status.name());
            EquipmentSummary current = groups.get(key);
            long quantity = current == null ? 0 : current.quantity();
            BigDecimal total = current == null ? BigDecimal.ZERO : current.totalVnd();
            groups.put(key, new EquipmentSummary(key.name(), key.modelName(), key.status(),
                    quantity + 1, total.add(machine.unitPriceVnd)));
        }
        return List.copyOf(groups.values());
    }
}
