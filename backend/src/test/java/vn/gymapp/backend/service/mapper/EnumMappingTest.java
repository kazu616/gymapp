package vn.gymapp.backend.service.mapper;

import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.api.Test;
import vn.gymapp.backend.controller.dto.request.catalog.CatalogFilterRequest;
import vn.gymapp.backend.model.entity.StaffAccount;
import vn.gymapp.backend.model.enums.FilterOperator;
import vn.gymapp.backend.model.enums.Gender;
import vn.gymapp.backend.model.enums.StaffRole;

import static org.junit.jupiter.api.Assertions.*;

class EnumMappingTest {
    @Test
    void partialUpdatePreservesMissingFieldsAndClearsExplicitNull() {
        StaffAccount staff = new StaffAccount();
        EntityMapper.apply(staff, Map.of("role", "PT", "gender", "FEMALE"));
        assertEquals(StaffRole.PT, staff.role);
        assertEquals(Gender.FEMALE, staff.gender);
        assertEquals("PT", EntityMapper.values(staff).get("role"));

        EntityMapper.apply(staff, Collections.singletonMap("gender", null));
        assertNull(staff.gender);
        assertEquals(StaffRole.PT, staff.role);
        assertThrows(IllegalArgumentException.class, () -> EntityMapper.apply(staff, Map.of("role", "INVALID")));
    }

    @Test
    void filterCodesKeepExistingWireFormat() {
        CatalogFilterRequest range = new CatalogFilterRequest("opened_on", "between", "2026-01-01", "2026-01-31");
        assertEquals(FilterOperator.BETWEEN, range.toFilter().operator());
        assertTrue(range.toFilter().operator().requiresDate());
        assertFalse(FilterOperator.fromCode("eq").requiresDate());
        assertThrows(IllegalArgumentException.class, () -> FilterOperator.fromCode("unknown"));
    }
}
