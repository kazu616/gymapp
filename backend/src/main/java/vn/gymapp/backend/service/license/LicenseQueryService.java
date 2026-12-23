package vn.gymapp.backend.service.license;

import java.time.*;
import java.util.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.*;
import vn.gymapp.backend.repository.*;
import vn.gymapp.backend.service.dto.license.LicenseData;

@Service
@Transactional(readOnly=true)
public class LicenseQueryService {
    private final EntityRepository entityRepository;
    private final LicenseSaleRepository licenseSaleRepository;

    public LicenseQueryService(
            EntityRepository entityRepository,
            LicenseSaleRepository licenseSaleRepository) {
        this.entityRepository = entityRepository;
        this.licenseSaleRepository = licenseSaleRepository;
    }

    public List<LicenseData> activeLicenses(long branch, LocalDateTime now) {
        List<LicenseSale> licenses = licenseSaleRepository.activeLicenses(branch, now);
        Long tenantId = entityRepository.get(Branch.class, branch).tenantId;
        return entityRepository.unwrap(licenses, LicenseSale.class).stream()
                .map(sale -> new LicenseData(sale.licenseUuid, tenantId, sale.branchId,
                        sale.startsAt, sale.expiresAt, sale.revokedAt, sale.signedPayload))
                .toList();
    }

    public boolean licenseOverlap(long branch,LocalDateTime start,LocalDateTime end){
        return licenseSaleRepository.countOverlaps(branch, end, start)>0;
    }
}
