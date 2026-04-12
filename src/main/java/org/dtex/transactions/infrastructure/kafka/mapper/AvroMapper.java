package org.dtex.transactions.infrastructure.kafka.mapper;

import com.dtex.transactions.events.TransactionCreatedEvent;
import jakarta.enterprise.context.ApplicationScoped;
import org.dtex.transactions.domain.Transaction;

/**
 * Mapper responsible for converting domain {@link Transaction}
 * aggregates into Avro {@link TransactionCreatedEvent} messages.
 *
 * <p>This class ensures Avro‑safe serialization by normalizing date/time
 * formats and numeric values, applying null‑safety, and enforcing Avro
 * schema constraints.</p>
 */
@ApplicationScoped
public class AvroMapper {

    /**
     * Converts a domain transaction into an Avro event.
     *
     * @param tx the domain transaction
     * @return the Avro event
     */
    public TransactionCreatedEvent toAvro(Transaction tx) {
        if (tx == null) {
            throw new IllegalArgumentException("Transaction cannot be null when mapping to Avro");
        }

        // ✅ Fecha siempre en ISO-8601
        String createdAtIso = tx.getCreatedAt() != null
                ? tx.getCreatedAt().withNano(0).toString()
                : null;

        String effectiveDateIso = tx.getEffectiveDate() != null
                ? tx.getEffectiveDate().withNano(0).toString()
                : null;

        // ✅ Manejo seguro de doubles
        Double safeSourceAmount = tx.getSourceAmount();
        Double safeRate = tx.getExchangeRateUsed();

        // ✅ Construcción del evento respetando el schema
        return TransactionCreatedEvent.newBuilder()
                .setTransactionId(tx.getTransactionId())
                .setTransactionType(tx.getTransactionType().name())
                .setSourceAccountId(tx.getSourceAccountId())
                .setDestinationAccountId(tx.getDestinationAccountId())

                // ✅ Si tu schema Avro exige STRING, hacemos toString.
                // Si exige DOUBLE, se cambia sin problemas.
                .setSourceAmount(safeSourceAmount != null ? safeSourceAmount.toString() : null)
                .setExchangeRateUsed(safeRate != null ? safeRate.toString() : null)

                .setEffectiveDate(effectiveDateIso)
                .setCreatedAt(createdAtIso)
                .build();
    }
}