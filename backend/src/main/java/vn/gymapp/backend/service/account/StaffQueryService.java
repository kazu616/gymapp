package vn.gymapp.backend.service.account;

import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gymapp.backend.model.entity.*;
import vn.gymapp.backend.repository.*;
import vn.gymapp.backend.service.dto.account.AccountData;
import vn.gymapp.backend.service.mapper.AccountMapper;

@Service
@Transactional(readOnly=true)
public class StaffQueryService {
    private final EntityRepository entityRepository;
    private final StaffAccountRepository staffAccountRepository;

    public StaffQueryService(
            EntityRepository entityRepository,
            StaffAccountRepository staffAccountRepository) {
        this.entityRepository = entityRepository;
        this.staffAccountRepository = staffAccountRepository;
    }

    public AccountData account(String username) {
        StaffAccount account = staffAccountRepository.findByUsernameAndIsActiveTrue(username);
        return AccountMapper.toData(entityRepository.unwrap(account, StaffAccount.class));
    }

    public AccountData account(long id) {
        StaffAccount account = staffAccountRepository.findByIdAndIsActiveTrue(id);
        return AccountMapper.toData(entityRepository.unwrap(account, StaffAccount.class));
    }

    public String coachName(long branch,long staff){
        return staffAccountRepository.staffName(branch, staff);
    }
}
