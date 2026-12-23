package vn.gymapp.backend.controller.mapper;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import vn.gymapp.backend.controller.dto.response.catalog.CatalogResponse;
import vn.gymapp.backend.controller.dto.response.catalog.MemberResponse;
import vn.gymapp.backend.model.entity.Member;
import vn.gymapp.backend.model.enums.Resource;
import vn.gymapp.backend.model.enums.PaymentMethod;
import vn.gymapp.backend.service.dto.membership.MembershipHistoryItem;
import vn.gymapp.backend.service.mapper.EntityMapper;

class CatalogMapperTest {
    private final ObjectMapper json = new ObjectMapper().findAndRegisterModules()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    private final CatalogMapper mapper = new CatalogMapper(json);

    @Test
    void partialEditClearsOnlyExplicitNullAndIgnoresScopeAndId() {
        Member member = new Member();
        member.id = 7L;
        member.branchId = 4L;
        member.email = "old@example.com";
        member.fullName = "Ngô Mộng Điệp";
        ObjectNode body = json.createObjectNode().putNull("email").put("branch_id", 9).put("id", 2)
                .put("date_of_birth", "1985-12-18").put("is_active", false);
        EntityMapper.apply(member, mapper.changes(Resource.MEMBER, body));
        assertEquals(7L, member.id);
        assertEquals(4L, member.branchId);
        assertNull(member.email);
        assertEquals("Ngô Mộng Điệp", member.fullName);
        assertEquals(LocalDate.of(1985, 12, 18), member.dateOfBirth);
        assertFalse(member.isActive);
    }

    @Test
    void responseExcludesInternalColumnsAndAbsentCoachFields() {
        CatalogResponse staff = mapper.response(Resource.STAFF, Map.of("id", 19, "password_hash", "hidden"));
        assertFalse(json.valueToTree(staff).has("password_hash"));
        CatalogResponse member = mapper.response(Resource.MEMBER, Map.of("id", 7, "coach_staff_id", 19));
        assertEquals(19L, assertInstanceOf(MemberResponse.class, member).coachStaffId());
        JsonNode node = json.valueToTree(member);
        assertTrue(node.has("coach_staff_id"));
        assertFalse(node.has("membership_history"));
        assertFalse(node.has("can_upgrade"));
    }

    @Test
    void membershipHistoryKeepsApiFieldNames() {
        MembershipHistoryItem item = new MembershipHistoryItem(12L, "Gói 6 tháng",
                null, null, null, null, PaymentMethod.CASH, 8L, null, null, null, null);
        CatalogResponse response = mapper.response(Resource.MEMBER,
                Map.of("id", 7L, "membership_history", List.of(item)));
        JsonNode history = json.valueToTree(response).path("membership_history").get(0);
        assertEquals("Gói 6 tháng", history.path("plan_name").asText());
        assertEquals(8L, history.path("renewed_from_id").asLong());
        assertEquals("CASH", history.path("payment_method").asText());
    }

    @Test
    void fractionalIdCannotSelectAnotherCoach() {
        ObjectNode body = json.createObjectNode().put("coach_staff_id", 3.5);
        assertThrows(IllegalArgumentException.class, () -> mapper.changes(Resource.MEMBER, body));
    }
}
