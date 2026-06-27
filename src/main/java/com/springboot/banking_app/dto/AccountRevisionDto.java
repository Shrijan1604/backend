package com.springboot.banking_app.dto;

import java.time.LocalDateTime;

public record AccountRevisionDto(
        Long accountId,
        int revisionNumber,
        String revisionType,
        String accountHolderName,
        Double balance,
        LocalDateTime revisionTimestamp
) {
}
