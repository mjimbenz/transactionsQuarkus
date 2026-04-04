package org.dtex.transactions.domain;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

import org.dtex.transactions.exception.DomainException;
import org.dtex.transactions.model.TransactionType;
import org.dtex.transactions.model.TransactionStatus;
import org.dtex.transactions.model.FxOperationType;

/**
 * Aggregate root representing a financial Transaction.
 *
 * <p>This class encapsulates all domain invariants and business rules
 * related to money transfers and FX operations. No infrastructure concerns
 * (persistence, serialization, REST) must leak into this class.</p>
 *
 * <p>Instances are created exclusively via static factory methods to ensure
 * invariants are enforced.</p>
 */
public class Transaction {

    // ----------- Fields (all private for full encapsulation) -----------

    private String transactionId;
    private TransactionType transactionType;
    private TransactionStatus status;

    // Transfer
    private String sourceAccountId;
    private String destinationAccountId;
    private Double amount;
    private String currency;

    // FX
    private FxOperationType fxOperation;
    private String sourceCurrency;
    private String targetCurrency;
    private Double sourceAmount;
    private Double exchangeRateUsed;
    private OffsetDateTime effectiveDate;

    // Metadata
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;


    // ---------------------------------------------------------------------
    //   CONSTRUCTOR (used only internally)
    // ---------------------------------------------------------------------
    public Transaction() {}


    // ---------------------------------------------------------------------
    //   FACTORY METHODS
    // ---------------------------------------------------------------------

    /**
     * Creates a transfer transaction.
     */
    public static Transaction createTransfer(
            String sourceAccountId,
            String destinationAccountId,
            Double amount,
            String currency) {

        validateAmount(amount);

        Transaction t = new Transaction();
        t.transactionId = UUID.randomUUID().toString();
        t.transactionType = TransactionType.TRANSFER;
        t.status = TransactionStatus.PENDING;

        t.sourceAccountId = Objects.requireNonNull(sourceAccountId, "sourceAccountId cannot be null");
        t.destinationAccountId = Objects.requireNonNull(destinationAccountId, "destinationAccountId cannot be null");
        t.amount = amount;
        t.currency = Objects.requireNonNull(currency, "currency cannot be null");

        t.initializeTimestamps();
        return t;
    }

    /**
     * Creates an FX transaction (BUY or SELL).
     */
    public static Transaction createFx(
            String sourceAccountId,
            FxOperationType operation,
            String sourceCurrency,
            String targetCurrency,
            Double sourceAmount,
            Double exchangeRateUsed,
            OffsetDateTime effectiveDate) {

        validateAmount(sourceAmount);

        Transaction t = new Transaction();
        t.transactionId = UUID.randomUUID().toString();

        t.transactionType = (operation == FxOperationType.BUY)
                ? TransactionType.FX_BUY
                : TransactionType.FX_SELL;

        t.status = TransactionStatus.PENDING;

        t.sourceAccountId = Objects.requireNonNull(sourceAccountId, "sourceAccountId cannot be null");
        t.fxOperation = Objects.requireNonNull(operation, "operation cannot be null");
        t.sourceCurrency = Objects.requireNonNull(sourceCurrency, "sourceCurrency cannot be null");
        t.targetCurrency = Objects.requireNonNull(targetCurrency, "targetCurrency cannot be null");
        t.sourceAmount = sourceAmount;

        t.exchangeRateUsed = Objects.requireNonNull(exchangeRateUsed, "exchangeRateUsed cannot be null");
        t.effectiveDate = effectiveDate;

        // Currency for FX operations = source currency
        t.currency = t.sourceCurrency;

        t.initializeTimestamps();
        return t;
    }

    private static void validateAmount(Double amount) {
        if (amount == null || amount <= 0) {
            throw new DomainException("Amount must be greater than zero");
        }
    }

    private void initializeTimestamps() {
        this.createdAt = OffsetDateTime.now();
        this.updatedAt = this.createdAt;
    }


    // ---------------------------------------------------------------------
    //   DOMAIN BEHAVIOR (business rules)
    // ---------------------------------------------------------------------

    /**
     * Cancels the transaction if allowed.
     */
    public void cancel() {
        if (this.status == TransactionStatus.COMPLETED) {
            throw new DomainException("Cannot cancel a completed transaction");
        }
        if (this.status == TransactionStatus.CANCELED) {
            throw new DomainException("Transaction is already canceled");
        }

        this.status = TransactionStatus.CANCELED;
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * Marks transaction as completed.
     */
    public void complete() {
        if (this.status == TransactionStatus.CANCELED) {
            throw new DomainException("Cannot complete a canceled transaction");
        }
        if (this.status == TransactionStatus.COMPLETED) {
            throw new DomainException("Transaction is already completed");
        }

        this.status = TransactionStatus.COMPLETED;
        this.updatedAt = OffsetDateTime.now();
    }


    // ---------------------------------------------------------------------
    //   GETTERS (no setters — immutable domain)
    // ---------------------------------------------------------------------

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

    public Double getExchangeRateUsed() { return exchangeRateUsed; }
    public OffsetDateTime getEffectiveDate() { return effectiveDate; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}