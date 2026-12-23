package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/cost")
public class BranchMonthCostCatalogController extends CatalogController {
    public BranchMonthCostCatalogController(CatalogRequests requests) {
        super(Resource.COST, requests);
    }
}
