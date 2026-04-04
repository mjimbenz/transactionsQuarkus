package org.dtex.transactions.domain;

import org.dtex.transactions.exception.DomainException;
import org.dtex.transactions.model.TransactionStatus;
import org.dtex.transactions.model.TransactionType;
import org.dtex.transactions.model.FxOperationType;

import java.lang.reflect.Field;
import java.time.OffsetDateTime;

public class TransactionReflectionBuilder {

    private final Transaction t = new Transaction();

    public TransactionReflectionBuilder withTransactionId(String value) {
        set("transactionId", value);
        return this;
    }

    public TransactionReflectionBuilder withTransactionType(String value) {
        set("transactionType", TransactionType.valueOf(value));
        return this;
    }

    public TransactionReflectionBuilder withStatus(String value) {
        set("status", TransactionStatus.valueOf(value));
        return this;
    }

    public TransactionReflectionBuilder withSourceAccountId(String value) {
        set("sourceAccountId", value);
        return this;
    }

    public TransactionReflectionBuilder withDestinationAccountId(String value) {
        set("destinationAccountId", value);
        return this;
    }

    public TransactionReflectionBuilder withAmount(Double value) {
        set("amount", value);
        return this;
    }

    public TransactionReflectionBuilder withCurrency(String value) {
        set("currency", value);
        return this;
    }

    public TransactionReflectionBuilder withFxOperation(String value) {
        if (value != null)
            set("fxOperation", FxOperationType.valueOf(value));
        return this;
    }

    public TransactionReflectionBuilder withSourceCurrency(String value) {
        set("sourceCurrency", value);
        return this;
    }

    public TransactionReflectionBuilder withTargetCurrency(String value) {
        set("targetCurrency", value);
        return this;
    }

    public TransactionReflectionBuilder withSourceAmount(Double value) {
        set("sourceAmount", value);
        return this;
    }

    public TransactionReflectionBuilder withExchangeRateUsed(Double value) {
        set("exchangeRateUsed", value);
        return this;
    }

    public TransactionReflectionBuilder withEffectiveDate(OffsetDateTime value) {
        set("effectiveDate", value);
        return this;
    }

    public TransactionReflectionBuilder withCreatedAt(OffsetDateTime value) {
        set("createdAt", value);
        return this;
    }

    public TransactionReflectionBuilder withUpdatedAt(OffsetDateTime value) {
        set("updatedAt", value);
        return this;
    }

    public Transaction build() { return t; }

    // === Reflection util ===

    private void set(String field, Object value) {
        try {
            Field f = Transaction.class.getDeclaredField(field);
            f.setAccessible(true);
            f.set(t, value);
        } catch (Exception ex) {
            throw new DomainException(ex.getMessage());
        }
    }

}
