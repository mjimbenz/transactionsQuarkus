package org.dtex.transactions.infrastructure.mapper;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.domain.TransactionReflectionBuilder;
import org.dtex.transactions.infrastructure.entity.TransactionEntity;

public class TransactionEntityMapper {

    public static TransactionEntity toEntity(Transaction domain) {
        TransactionEntity e = new TransactionEntity();
        e.transactionId = domain.getTransactionId();
        e.transactionType = domain.getTransactionType().toString();
        e.status = domain.getStatus().toString();

        e.sourceAccountId = domain.getSourceAccountId();
        e.destinationAccountId = domain.getDestinationAccountId();
        e.amount = domain.getAmount();
        e.currency = domain.getCurrency();

        e.fxOperation = domain.getFxOperation() != null ? domain.getFxOperation().toString() : null;
        e.sourceCurrency = domain.getSourceCurrency();
        e.targetCurrency = domain.getTargetCurrency();
        e.sourceAmount = domain.getSourceAmount();


        e.exchangeRateUsed = domain.getExchangeRateUsed();
        e.effectiveDate = domain.getEffectiveDate();


        e.createdAt = domain.getCreatedAt();
        e.updatedAt = domain.getUpdatedAt();
        return e;
    }

    public static Transaction toDomain(TransactionEntity e) {

        Transaction t = new TransactionReflectionBuilder()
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

        return t;
    }

}
