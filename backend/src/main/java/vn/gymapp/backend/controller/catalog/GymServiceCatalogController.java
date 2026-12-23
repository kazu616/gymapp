package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/service")
public class GymServiceCatalogController extends CatalogController {
    public GymServiceCatalogController(CatalogRequests requests) {
        super(Resource.SERVICE, requests);
    }
}
