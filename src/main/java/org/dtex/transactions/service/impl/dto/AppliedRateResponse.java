package org.dtex.transactions.service.impl.dto;

import lombok.Builder;

import java.time.OffsetDateTime;

/**
 * Represents the applied exchange rate result during an FX transaction.
 *
 * @param amount        the resulting converted amount
 * @param rateApplied   the exchange rate applied to the transaction
 * @param effectiveDate the date and time when the applied rate became effective
 */
@Builder
public record AppliedRateResponse(
        Double amount,
        Double rateApplied,
        OffsetDateTime effectiveDate
) {
    public AppliedRateResponse {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }
        if (rateApplied == null || rateApplied <= 0) {
            throw new IllegalArgumentException("rateApplied must be greater than 0");
        }
    }
}