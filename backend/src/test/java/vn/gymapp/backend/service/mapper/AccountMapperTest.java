package vn.gymapp.backend.service.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import vn.gymapp.backend.controller.dto.response.auth.SessionResponse;
import vn.gymapp.backend.model.entity.StaffAccount;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.model.enums.StaffRole;
import vn.gymapp.backend.service.dto.account.AccountData;

class AccountMapperTest {
    @Test
    void sessionKeepsBranchAndTenantButNeverExposesPasswordHash() throws Exception {
        StaffAccount account = new StaffAccount();
        account.id = 11L;
        account.branchId = 4L;
        account.tenantId = 2L;
        account.fullName = "Nguyễn Hoài Việt";
        account.role = StaffRole.BRANCH_ADMIN;
        account.passwordHash = "internal-test-value";

        AccountData data = AccountMapper.toData(account);
        SessionUser user = AccountMapper.toSessionUser(data);
        SessionResponse response = SessionResponse.from(user);
        assertEquals(new SessionResponse(11L, 4L, 2L, account.fullName, account.role.name()), response);
        assertTrue(user.manager());
        assertEquals(account.passwordHash, data.passwordHash());
        ObjectMapper mapper = new ObjectMapper();
        assertFalse(mapper.writeValueAsString(data).contains(account.passwordHash));
        assertFalse(mapper.writeValueAsString(response).contains(account.passwordHash));
        assertFalse(data.toString().contains(account.passwordHash));
    }
}
