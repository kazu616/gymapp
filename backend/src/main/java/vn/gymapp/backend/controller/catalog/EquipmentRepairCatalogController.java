package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/repair")
public class EquipmentRepairCatalogController extends CatalogController {
    public EquipmentRepairCatalogController(CatalogRequests requests) {
        super(Resource.REPAIR, requests);
    }
}
