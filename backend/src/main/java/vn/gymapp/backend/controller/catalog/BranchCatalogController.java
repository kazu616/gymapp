package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/branch")
public class BranchCatalogController extends CatalogController {
    public BranchCatalogController(CatalogRequests requests) {
        super(Resource.BRANCH, requests);
    }
}
