package org.dtex.transactions.domain;

import jakarta.enterprise.context.ApplicationScoped;
import org.dtex.transactions.model.FxOperationType;

import java.time.OffsetDateTime;

/**
 * Domain factory responsible for creating Transaction aggregates
 * in a consistent and expressive way.
 *
 * <p>This class belongs strictly to the domain layer and contains
 * no framework dependencies (CDI, JPA, REST, Swagger, etc.).
 * It delegates invariant enforcement to the Transaction aggregate.</p>
 *
 * <p>Factories are useful to express intent and hide construction
 * details, especially when multiple creation paths exist.</p>
 */
@ApplicationScoped
public class TransactionFactory {

    /**
     * Creates a transfer transaction aggregate.
     */
    public Transaction createTransfer(
            String sourceAccountId,
            String destinationAccountId,
            Double amount,
            String currency
    ) {
        return Transaction.createTransfer(
                sourceAccountId,
                destinationAccountId,
                amount,
                currency
        );
    }

    /**
     * Creates an FX operation transaction aggregate (BUY or SELL).
     */
    public Transaction createFx(
            String sourceAccountId,
            FxOperationType operation,
            String sourceCurrency,
            String targetCurrency,
            Double sourceAmount,
            Double exchangeRateUsed,
            OffsetDateTime effectiveDate
    ) {
        return Transaction.createFx(
                sourceAccountId,
                operation,
                sourceCurrency,
                targetCurrency,
                sourceAmount,
                exchangeRateUsed,
                effectiveDate
        );
    }
}