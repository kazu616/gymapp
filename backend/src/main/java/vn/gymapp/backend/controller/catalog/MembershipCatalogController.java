package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/membership")
public class MembershipCatalogController extends CatalogController {
    public MembershipCatalogController(CatalogRequests requests) {
        super(Resource.MEMBERSHIP, requests);
    }
}
