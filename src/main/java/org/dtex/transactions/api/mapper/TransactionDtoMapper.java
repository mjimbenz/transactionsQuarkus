package org.dtex.transactions.api.mapper;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.model.TransactionResponse;
import java.time.OffsetDateTime;
import java.util.Date;

public class TransactionDtoMapper {

    public static TransactionResponse toDto(Transaction t) {

        if (t == null) return null;

        TransactionResponse dto = new TransactionResponse();

        dto.setTransactionId(t.getTransactionId());
        dto.setTransactionType(t.getTransactionType());
        dto.setStatus(t.getStatus());

        dto.setSourceAccountId(t.getSourceAccountId());
        dto.setDestinationAccountId(t.getDestinationAccountId());

        dto.setAmount(t.getAmount());
        dto.setCurrency(t.getCurrency());

        dto.setSourceCurrency(t.getSourceCurrency());
        dto.setTargetCurrency(t.getTargetCurrency());
        dto.setAmount(t.getSourceAmount());

        dto.setExchangeRateUsed(t.getExchangeRateUsed());
        dto.setEffectiveDate(toDate(t.getEffectiveDate()));

        dto.setCreatedAt(toDate(t.getCreatedAt()));

        return dto;
    }

    private static Date toDate(OffsetDateTime localDate) {
        if (localDate == null) return null;
        return Date.from(localDate.toInstant());

    }

}

