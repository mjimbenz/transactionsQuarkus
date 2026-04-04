package org.dtex.transactions.infrastructure.kafka;


import com.dtex.transactions.events.TransactionCreatedEvent;
import jakarta.enterprise.context.ApplicationScoped;
import org.dtex.transactions.domain.Transaction;


@ApplicationScoped
public class AvroMapper {

    public TransactionCreatedEvent toAvro(Transaction tx) {

        // ✅ Normalizar fechas Avro-safe
        String createdAt = tx.getCreatedAt().toString();

        String effectiveDate = tx.getEffectiveDate() != null
                ? tx.getEffectiveDate().withNano(0).toLocalDateTime().toString()
                : null;

        // ✅ Normalizar Double Avro-safe
        Double safeSourceAmount = tx.getSourceAmount() != null
                ? Double.valueOf(tx.getSourceAmount().toString())
                : null;

        Double safeExchangeRate = tx.getExchangeRateUsed() != null
                ? Double.valueOf(tx.getExchangeRateUsed().toString())
                : null;

        return TransactionCreatedEvent.newBuilder()
                .setTransactionId(tx.getTransactionId())
                .setTransactionType(tx.getTransactionType().toString())
                .setSourceAccountId(tx.getSourceAccountId())
                .setDestinationAccountId(tx.getDestinationAccountId())
                .setSourceAmount(safeSourceAmount.toString())
                .setExchangeRateUsed(safeExchangeRate.toString())
                .setEffectiveDate(effectiveDate)
                .setCreatedAt(createdAt)
                .build();
    }
}

