package vn.gymapp.backend.service.equipment;

import java.util.*;
import org.springframework.stereotype.Service;
import static vn.gymapp.backend.model.enums.Resource.*;
import static vn.gymapp.backend.util.CatalogValidationUtil.*;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.enums.EquipmentStatus;
import vn.gymapp.backend.service.catalog.CatalogAccessService;
import vn.gymapp.backend.service.catalog.CatalogDataService;

@Service
public class EquipmentService {
    private final EquipmentQueryService equipmentQueries;
    private final CatalogDataService catalog;
    private final CatalogAccessService catalogAccess;

    EquipmentService(
            EquipmentQueryService equipmentQueries,
            CatalogDataService catalog,
            CatalogAccessService catalogAccess) {
        this.equipmentQueries = equipmentQueries;
        this.catalog = catalog;
        this.catalogAccess = catalogAccess;
    }

    public void validateEquipment(Map<String, Object> merged) {
        requiredFields(merged,"asset_code","name","status","unit_price_vnd");
        amount(merged,"unit_price_vnd");
    }

    public void validateRepair(long branch, Object key, Map<String, Object> previous, Map<String, Object> merged) {
        requiredFields(merged,"equipment_id","started_at");
        long equipment=id(merged,"equipment_id");
        catalogAccess.find(EQUIPMENT,branch,equipment);
        if(key!=null && !Objects.equals(String.valueOf(previous.get("equipment_id")),String.valueOf(merged.get("equipment_id"))))
            throw Problem.invalid("Phiếu sửa phải giữ thiết bị ban đầu.");
        if(merged.get("finished_at")==null && equipmentQueries.openRepair(branch,equipment,key==null?0:Long.parseLong(key.toString())))
            throw Problem.conflict("Thiết bị đã có một phiếu sửa đang mở.");
        if(merged.get("finished_at")!=null) amount(merged,"cost_vnd");
    }

    public void updateStatus(long branch, Map<String, Object> repair) {
        long equipmentId = id(repair, "equipment_id");
        boolean finished = repair.get("finished_at") != null;
        if (finished && equipmentQueries.openRepair(branch, equipmentId, 0)) return;
        String status = finished ? EquipmentStatus.ACTIVE.name() : EquipmentStatus.IN_REPAIR.name();
        catalog.update(EQUIPMENT, branch, equipmentId, Map.of("status", status));
    }
}
