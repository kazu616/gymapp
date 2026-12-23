package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/tenant")
public class TenantCatalogController extends CatalogController {
    public TenantCatalogController(CatalogRequests requests) {
        super(Resource.TENANT, requests);
    }
}
