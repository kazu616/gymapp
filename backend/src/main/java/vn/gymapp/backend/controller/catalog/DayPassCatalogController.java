package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping({"/api/catalog/day-pass", "/api/catalog/day_pass"})
public class DayPassCatalogController extends CatalogController {
    public DayPassCatalogController(CatalogRequests requests) {
        super(Resource.DAY_PASS, requests);
    }
}
