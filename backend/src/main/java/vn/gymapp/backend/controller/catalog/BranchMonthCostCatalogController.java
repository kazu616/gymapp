package vn.gymapp.backend.controller.catalog;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.response.catalog.CostDefaultsResponse;
import vn.gymapp.backend.controller.security.CurrentSession;
import vn.gymapp.backend.model.enums.Resource;
import vn.gymapp.backend.service.branch.BranchCostService;
import vn.gymapp.backend.service.dto.branch.CostDefaults;

@RestController
@RequestMapping("/api/catalog/cost")
public class BranchMonthCostCatalogController extends CatalogController {
    private final CurrentSession session;
    private final BranchCostService costs;

    public BranchMonthCostCatalogController(CatalogRequests requests, CurrentSession session, BranchCostService costs) {
        super(Resource.COST, requests);
        this.session = session;
        this.costs = costs;
    }

    @GetMapping("/defaults")
    public CostDefaultsResponse defaults(HttpServletRequest request) {
        CostDefaults defaults = costs.defaults(session.current(request));
        return new CostDefaultsResponse(defaults.periodMonth(), defaults.payrollVnd());
    }
}
