package org.dtex.transactions.infrastructure.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "transactions")
public class TransactionEntity {

    @Id
    @Column(name = "transaction_id")
    public String transactionId;

    @Column(name = "transaction_type", nullable = false)
    public String transactionType;

    @Column(name = "status", nullable = false)
    public String status;

    @Column(name = "source_account_id")
    public String sourceAccountId;

    @Column(name = "destination_account_id")
    public String destinationAccountId;

    @Column(name = "amount")
    public Double amount;

    @Column(name = "currency")
    public String currency;

    @Column(name = "fx_operation")
    public String fxOperation;

    @Column(name = "source_currency")
    public String sourceCurrency;

    @Column(name = "target_currency")
    public String targetCurrency;

    @Column(name = "source_amount")
    public Double sourceAmount;


    @Column(name = "exchange_rate_used")
    public Double exchangeRateUsed;

    @Column(name = "effective_date")
    public OffsetDateTime effectiveDate;


    @Column(name = "created_at")
    public OffsetDateTime createdAt;

    @Column(name = "updated_at")
    public OffsetDateTime updatedAt;
}
