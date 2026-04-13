package org.dtex.transactions.service.messaging;

import com.dtex.transactions.events.TransactionCanceledEvent;
import com.dtex.transactions.events.TransactionCreatedEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.infrastructure.kafka.mapper.AvroMapper;
import org.jboss.logging.Logger;

/**
 * Kafka producer responsible for publishing TransactionCreatedEvent messages
 * to the "transactions-created" topic using Avro serialization.
 *
 * <p>This component converts the domain Transaction entity to its Avro
 * representation and asynchronously sends it to Kafka.
 *
 * <p><b>Key responsibilities:</b>
 * <ul>
 *   <li>Map domain entities to Avro event models</li>
 *   <li>Produce events asynchronously using the injected Kafka producer</li>
 *   <li>Handle delivery callbacks and log outcomes</li>
 * </ul>
 *
 * <p>The producer bean (@Named("producer")) must be configured with Avro serializers
 * and Schema Registry connectivity.
 */
@ApplicationScoped
public class TransactionCProducerKafkaService {

    private static final Logger LOG = Logger.getLogger(TransactionCProducerKafkaService.class);

    /** Kafka producer for TransactionCreatedEvent messages. */
    @Inject
    @Named("dlq-producer")
    Producer<String, TransactionCanceledEvent> producer;

    /** Mapper that converts domain objects to Avro representations. */
    @Inject
    AvroMapper mapper;

    private static final String TOPIC = "transactions-canceled";

    /**
     * Sends a TransactionCreatedEvent to Kafka using Avro serialization.
     *
     * <p>Performs domain-to-Avro mapping and publishes the event asynchronously.
     * Any exception during publishing is logged; Kafka will handle retries based
     * on producer configuration.
     *
     * @param transaction domain Transaction entity to send
     */
    public void sendTransaction(Transaction transaction) {
        TransactionCanceledEvent event = TransactionCanceledEvent.newBuilder()
                .setTransactionId(transaction.getTransactionId())
                .setStatus(transaction.getStatus().name())
                .setCanceledAt(transaction.getCreatedAt().toString())
                .build();

        ProducerRecord<String, TransactionCanceledEvent> record = new ProducerRecord<>(
                TOPIC,
                event.getTransactionId(), // ✅ always good to include a key
                event
        );

        producer.send(record, (metadata, exception) -> {
            if (exception != null) {
                LOG.errorf("❌ Failed to publish TransactionCreatedEvent for tx=%s. Reason: %s",
                        event.getTransactionId(), exception.getMessage());
            } else {
                LOG.infof("✅ TransactionCreatedEvent published. topic=%s partition=%d offset=%d tx=%s",
                        metadata.topic(),
                        metadata.partition(),
                        metadata.offset(),
                        event.getTransactionId());
            }
        });
    }
}