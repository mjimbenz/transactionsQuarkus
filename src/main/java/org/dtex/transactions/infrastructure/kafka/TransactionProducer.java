package org.dtex.transactions.infrastructure.kafka;

import com.dtex.transactions.events.TransactionCreatedEvent;
import io.smallrye.reactive.messaging.kafka.KafkaRecord;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.dtex.transactions.domain.Transaction;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

import org.jboss.logging.Logger;

/**
 * Kafka producer responsible for publishing {@link TransactionCreatedEvent}
 * messages to the "transactions-out" channel.
 *
 * Uses an Avro mapper to convert domain transactions into event payloads.
 */
@ApplicationScoped
public class TransactionProducer {

    private static final Logger LOG = Logger.getLogger(TransactionProducer.class);

    @Inject
    @Channel("transactions-out")
    Emitter<TransactionCreatedEvent> emitter;

    @Inject
    AvroMapper mapper;

    /**
     * Publishes a domain {@link Transaction} as a {@link TransactionCreatedEvent}
     * to Kafka via the "transactions-out" channel.
     *
     * @param tx domain transaction to send
     */
    public void publish(Transaction tx) {
        TransactionCreatedEvent event = mapper.toAvro(tx);

        emitter.send(event)
                .whenComplete((res, ex) -> {
                    if (ex != null) {
                        LOG.errorf(ex,
                                "❌ Error sending TransactionCreatedEvent to Kafka. transactionId=%s",
                                event.getTransactionId());
                    } else {
                        LOG.infof("✅ TransactionCreatedEvent sent successfully. transactionId=%s",
                                event.getTransactionId());
                    }
                });
    }
}