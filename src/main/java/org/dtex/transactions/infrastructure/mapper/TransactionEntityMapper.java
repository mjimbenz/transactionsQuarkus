package org.dtex.transactions.infrastructure.mapper;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.domain.TransactionReflectionBuilder;
import org.dtex.transactions.infrastructure.entity.TransactionEntity;

/**
 * Mapper responsible for converting between domain {@link Transaction}
 * aggregates and persistence {@link TransactionEntity} objects.
 */
public final class TransactionEntityMapper {

    private TransactionEntityMapper() {}

    // -------------------------------------------------------------------------
    //  DOMAIN → ENTITY
    // -------------------------------------------------------------------------
    public static TransactionEntity toEntity(Transaction domain) {
        if (domain == null) return null;

        TransactionEntity e = new TransactionEntity();

        e.setTransactionId(domain.getTransactionId());
        e.setTransactionType(enumToString(domain.getTransactionType()));
        e.setStatus(enumToString(domain.getStatus()));

        e.setSourceAccountId(domain.getSourceAccountId());
        e.setDestinationAccountId(domain.getDestinationAccountId());
        e.setAmount(domain.getAmount());
        e.setCurrency(domain.getCurrency());

        e.setFxOperation(enumToString(domain.getFxOperation()));
        e.setSourceCurrency(domain.getSourceCurrency());
        e.setTargetCurrency(domain.getTargetCurrency());
        e.setSourceAmount(domain.getSourceAmount());
        e.setExchangeRateUsed(domain.getExchangeRateUsed());
        e.setEffectiveDate(domain.getEffectiveDate());

        e.setCreatedAt(domain.getCreatedAt());
        e.setUpdatedAt(domain.getUpdatedAt());

        return e;
    }

    // -------------------------------------------------------------------------
    //  ENTITY → DOMAIN
    // -------------------------------------------------------------------------
    public static Transaction toDomain(TransactionEntity e) {
        if (e == null) return null;

        return new TransactionReflectionBuilder()
                .withTransactionId(e.getTransactionId())
                .withTransactionType(e.getTransactionType())
                .withStatus(e.getStatus())
                .withSourceAccountId(e.getSourceAccountId())
                .withDestinationAccountId(e.getDestinationAccountId())
                .withAmount(e.getAmount())
                .withCurrency(e.getCurrency())

                .withFxOperation(e.getFxOperation())
                .withSourceCurrency(e.getSourceCurrency())
                .withTargetCurrency(e.getTargetCurrency())
                .withSourceAmount(e.getSourceAmount())

                .withExchangeRateUsed(e.getExchangeRateUsed())
                .withEffectiveDate(e.getEffectiveDate())

                .withCreatedAt(e.getCreatedAt())
                .withUpdatedAt(e.getUpdatedAt())
                .build();
    }

    // -------------------------------------------------------------------------
    private static String enumToString(Enum<?> enumValue) {
        return enumValue != null ? enumValue.name() : null;
    }
}