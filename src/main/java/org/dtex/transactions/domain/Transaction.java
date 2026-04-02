package org.dtex.transactions.domain;


import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.dtex.transactions.exception.DomainException;
import org.dtex.transactions.model.TransactionType;
import org.dtex.transactions.model.TransactionStatus;
import org.dtex.transactions.model.FxOperationType;

public class Transaction {

    private String transactionId;
    private TransactionType transactionType;
    private TransactionStatus status;

    // Transfer fields
    private String sourceAccountId;
    private String destinationAccountId;
    private Double amount;
    private String currency;

    private Double exchangeRateUsed;
    private OffsetDateTime effectiveDate;


    // FX fields
    private FxOperationType fxOperation;
    private String sourceCurrency;
    private String targetCurrency;
    private Double sourceAmount;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public Transaction() {}

    // ======= FACTORY METHODS =======

    public static Transaction createTransfer(
            String sourceAccountId,
            String destinationAccountId,
            Double amount,
            String currency) {

        if (amount == null || amount <= 0) {
            throw new DomainException("Amount must be greater than zero");
        }

        Transaction t = new Transaction();
        t.transactionId = UUID.randomUUID().toString();
        t.transactionType = TransactionType.TRANSFER;
        t.status = TransactionStatus.PENDING;

        t.sourceAccountId = sourceAccountId;
        t.destinationAccountId = destinationAccountId;
        t.amount = amount;
        t.currency = currency;

        t.createdAt = OffsetDateTime.now();
        t.updatedAt = t.createdAt;

        return t;
    }

    public static Transaction createFx(

            String sourceAccountId,
            FxOperationType operation,
            String sourceCurrency,
            String targetCurrency,
            Double sourceAmount,
            Double exchangeRateUsed,
            OffsetDateTime effectiveDate
    ) {

        if (sourceAmount == null || sourceAmount <= 0)
            throw new IllegalArgumentException("Source amount must be greater than zero");

        Transaction t = new Transaction();
        t.transactionId = UUID.randomUUID().toString();

        t.transactionType = operation == FxOperationType.BUY ?
                TransactionType.FX_BUY :
                TransactionType.FX_SELL;

        t.status = TransactionStatus.PENDING;

        t.sourceAccountId = sourceAccountId;
        t.fxOperation = operation;
        t.sourceCurrency = sourceCurrency;
        t.targetCurrency = targetCurrency;
        t.sourceAmount = sourceAmount;
        t.currency = sourceCurrency;
        // ✅ Nuevos campos
        t.exchangeRateUsed = exchangeRateUsed;
        t.effectiveDate = effectiveDate;

        t.createdAt = OffsetDateTime.now();
        t.updatedAt = t.createdAt;

        return t;

    }

    // ======= DOMAIN BEHAVIOR =======

    public void cancel() {
        if (this.status == TransactionStatus.COMPLETED) {
            throw new DomainException("Cannot cancel a completed transaction");
        }
        this.status = TransactionStatus.CANCELED;
        this.updatedAt = OffsetDateTime.now();
    }

    public void complete() {
        if (this.status == TransactionStatus.CANCELED) {
            throw new DomainException("Cannot complete a canceled transaction");
        }
        this.status = TransactionStatus.COMPLETED;
        this.updatedAt = OffsetDateTime.now();
    }

    // ======= GETTERS =======

    public String getTransactionId() { return transactionId; }
    public TransactionType getTransactionType() { return transactionType; }
    public TransactionStatus getStatus() { return status; }

    public String getSourceAccountId() { return sourceAccountId; }
    public String getDestinationAccountId() { return destinationAccountId; }

    public Double getAmount() { return amount; }
    public String getCurrency() { return currency; }

    public FxOperationType getFxOperation() { return fxOperation; }
    public String getSourceCurrency() { return sourceCurrency; }
    public String getTargetCurrency() { return targetCurrency; }
    public Double getSourceAmount() { return sourceAmount; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }

    public OffsetDateTime getEffectiveDate() {
        return effectiveDate;
    }

    public Double getExchangeRateUsed() {
        return exchangeRateUsed;
    }
}
