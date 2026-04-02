package org.dtex.transactions.api.mapper;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.model.TransactionResponse;

public class TransactionDtoMapper {

    public static org.dtex.transactions.model.TransactionResponse toDto(Transaction t) {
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

//        dto.setCreatedAt(t.getCreatedAt());
//        dto.setUpdatedAt(t.getUpdatedAt());

        return dto;
    }
}

