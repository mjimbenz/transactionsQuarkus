package org.dtex.transactions.infrastructure.mapper;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.domain.TransactionReflectionBuilder;
import org.dtex.transactions.infrastructure.entity.TransactionEntity;

/**
 * Mapper responsible for converting between domain {@link Transaction}
 * aggregates and persistence {@link TransactionEntity} objects.
 *
 * <p>This class ensures that the domain layer remains persistence-agnostic,
 * following Clean Architecture / Hexagonal Architecture principles.</p>
 *
 * <p>All mappings must remain symmetrical and deterministic. New fields must
 * always be added consistently in both directions.</p>
 */
public final class TransactionEntityMapper {

    private TransactionEntityMapper() {
        // Utility class — prevents instantiation
    }

    /**
     * Converts a domain {@link Transaction} aggregate into a persistence {@link TransactionEntity}.
     *
     * @param domain the domain transaction to convert
     * @return the mapped JPA entity
     */
    public static TransactionEntity toEntity(Transaction domain) {
        if (domain == null) return null;

        TransactionEntity e = new TransactionEntity();
        e.transactionId = domain.getTransactionId();
        e.transactionType = enumToString(domain.getTransactionType());
        e.status = enumToString(domain.getStatus());

        e.sourceAccountId = domain.getSourceAccountId();
        e.destinationAccountId = domain.getDestinationAccountId();
        e.amount = domain.getAmount();
        e.currency = domain.getCurrency();

        e.fxOperation = enumToString(domain.getFxOperation());
        e.sourceCurrency = domain.getSourceCurrency();
        e.targetCurrency = domain.getTargetCurrency();
        e.sourceAmount = domain.getSourceAmount();

        e.exchangeRateUsed = domain.getExchangeRateUsed();
        e.effectiveDate = domain.getEffectiveDate();

        e.createdAt = domain.getCreatedAt();
        e.updatedAt = domain.getUpdatedAt();

        return e;
    }

    /**
     * Converts a JPA {@link TransactionEntity} into a domain {@link Transaction} aggregate.
     *
     * <p>Uses {@link TransactionReflectionBuilder} to reconstruct an immutable
     * domain object including private fields.</p>
     *
     * @param e the JPA entity
     * @return the reconstructed domain aggregate
     */
    public static Transaction toDomain(TransactionEntity e) {
        if (e == null) return null;

        return new TransactionReflectionBuilder()
                .withTransactionId(e.transactionId)
                .withTransactionType(e.transactionType)
                .withStatus(e.status)
                .withSourceAccountId(e.sourceAccountId)
                .withDestinationAccountId(e.destinationAccountId)
                .withAmount(e.amount)
                .withCurrency(e.currency)
                .withFxOperation(e.fxOperation)
                .withSourceCurrency(e.sourceCurrency)
                .withTargetCurrency(e.targetCurrency)
                .withSourceAmount(e.sourceAmount)
                .withExchangeRateUsed(e.exchangeRateUsed)
                .withEffectiveDate(e.effectiveDate)
                .withCreatedAt(e.createdAt)
                .withUpdatedAt(e.updatedAt)
                .build();
    }

    // ---------------------------------------------------------
    // UTILITIES
    // ---------------------------------------------------------

    private static String enumToString(Enum<?> enumValue) {
        return enumValue != null ? enumValue.name() : null;
    }
}