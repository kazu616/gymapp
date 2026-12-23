package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/plan")
public class PlanCatalogController extends CatalogController {
    public PlanCatalogController(CatalogRequests requests) {
        super(Resource.PLAN, requests);
    }
}
