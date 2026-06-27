package com.springboot.banking_app.service;

import com.springboot.banking_app.dto.AccountRevisionDto;
import com.springboot.banking_app.entity.Account;
import jakarta.persistence.EntityManager;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class AccountAuditService {

    private final EntityManager entityManager;

    public AccountAuditService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public List<AccountRevisionDto> getRevisions(Long accountId) {
        AuditReader reader = AuditReaderFactory.get(entityManager);
        List<Number> revisions = reader.getRevisions(Account.class, accountId);
        List<AccountRevisionDto> result = new ArrayList<>();

        for (Number rev : revisions) {
            Account account = reader.find(Account.class, accountId, rev);
            Date revisionDate = reader.getRevisionDate(rev);
            result.add(new AccountRevisionDto(
                    account.getId(),
                    rev.intValue(),
                    "REVISION",
                    account.getAccountHolderName(),
                    account.getBalance(),
                    LocalDateTime.ofInstant(
                            Instant.ofEpochMilli(revisionDate.getTime()),
                            ZoneId.systemDefault())
            ));
        }
        return result;
    }
}
