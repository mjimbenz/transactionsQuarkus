package org.dtex.transactions.service.impl.dto;

import lombok.Builder;

import java.time.OffsetDateTime;

@Builder
public record AppliedRateRespose(
        Double amount,
        Double rateApplied,
        OffsetDateTime effectiveDate
) {
}
