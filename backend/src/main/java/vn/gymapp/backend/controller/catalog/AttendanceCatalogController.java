package vn.gymapp.backend.controller.catalog;

import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.model.enums.Resource;

@RestController
@RequestMapping("/api/catalog/attendance")
public class AttendanceCatalogController extends CatalogController {
    public AttendanceCatalogController(CatalogRequests requests) {
        super(Resource.ATTENDANCE, requests);
    }
}
