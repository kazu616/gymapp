package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/member")
public class MemberCatalogController extends CatalogController {
    public MemberCatalogController(CatalogRequests requests) {
        super(Resource.MEMBER, requests);
    }
}
