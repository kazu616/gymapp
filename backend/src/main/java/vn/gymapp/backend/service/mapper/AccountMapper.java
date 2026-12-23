package vn.gymapp.backend.service.mapper;

import vn.gymapp.backend.model.entity.StaffAccount;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.service.dto.account.AccountData;

public final class AccountMapper {
    private AccountMapper() {}

    public static AccountData toData(StaffAccount account) {
        if (account == null) return null;
        return new AccountData(account.id, account.branchId, account.tenantId, account.fullName,
                account.role, account.passwordHash, account.shiftStartsAt, account.shiftEndsAt);
    }

    public static SessionUser toSessionUser(AccountData account) {
        return new SessionUser(account.id(), account.branchId(), account.tenantId(), account.fullName(), account.role());
    }
}
