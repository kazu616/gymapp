package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/equipment")
public class EquipmentCatalogController extends CatalogController {
    public EquipmentCatalogController(CatalogRequests requests) {
        super(Resource.EQUIPMENT, requests);
    }
}
