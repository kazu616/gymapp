package vn.gymapp.backend.service.branch;

import java.time.*;
import java.util.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.*;
import vn.gymapp.backend.repository.*;
import vn.gymapp.backend.service.dto.account.BranchSummary;

@Service
@Transactional(readOnly=true)
public class TenantQueryService {
    private final EntityRepository entityRepository;
    private final BranchRepository branchRepository;
    private final TenantRepository tenantRepository;

    public TenantQueryService(
            EntityRepository entityRepository,
            BranchRepository branchRepository,
            TenantRepository tenantRepository) {
        this.entityRepository = entityRepository;
        this.branchRepository = branchRepository;
        this.tenantRepository = tenantRepository;
    }

    public boolean activeTenant(long tenant){return tenantRepository.countByIdAndIsActiveTrue(tenant)>0;}

    public String tenantName(long tenant){return tenantRepository.legalName(tenant);}

    public boolean branchBelongs(long branch,long tenant){return branchRepository.countByIdAndTenantId(branch, tenant)>0;}

    public List<BranchSummary> tenantBranches(long tenant) {
        return entityRepository.unwrap(branchRepository.findByTenantIdOrderByIdAsc(tenant), Branch.class)
                .stream().map(branch -> new BranchSummary(branch.id, branch.name)).toList();
    }
}
