package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/staff")
public class StaffAccountCatalogController extends CatalogController {
    public StaffAccountCatalogController(CatalogRequests requests) {
        super(Resource.STAFF, requests);
    }
}
