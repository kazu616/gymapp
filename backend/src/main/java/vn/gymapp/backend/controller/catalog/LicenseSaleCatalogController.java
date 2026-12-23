package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/license")
public class LicenseSaleCatalogController extends CatalogController {
    public LicenseSaleCatalogController(CatalogRequests requests) {
        super(Resource.LICENSE, requests);
    }
}
