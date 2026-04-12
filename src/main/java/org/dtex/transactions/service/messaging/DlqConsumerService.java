package org.dtex.transactions.service.messaging;

import com.dtex.transactions.events.TransactionCanceledEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.jboss.logging.Logger;

import java.time.Duration;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Dead Letter Queue (DLQ) Consumer Service.
 *
 * <p>This service listens to the DLQ topic ("transactions-canceled-dlq") and logs
 * detailed information about failed transaction cancellation events.
 *
 * <p>Design notes:
 * <ul>
 *   <li>Runs as a background consumer initialized on application startup.</li>
 *   <li>Uses virtual threads to process each DLQ record independently.</li>
 *   <li>Does NOT attempt retries or reprocessing — this service is strictly for monitoring and observability.</li>
 *   <li>Displays message headers, partition, offset, and event details for troubleshooting.</li>
 * </ul>
 *
 * <p>This component is meant to be used in observability/support dashboards,
 * giving visibility into which messages failed processing and why.
 */
@ApplicationScoped
public class DlqConsumerService {

    private static final Logger LOGGER = Logger.getLogger(DlqConsumerService.class);

    /** Topic where failed TransactionCanceledEvent messages are redirected. */
    private static final String DLQ_TOPIC = "transactions-canceled-dlq";

    /** Kafka consumer for DLQ messages. */
    @Inject
    @Named("dlq-consumer")
    Consumer<String, TransactionCanceledEvent> consumer;

    /**
     * Executor based on virtual threads.
     * Each DLQ message is processed independently for better parallel throughput.
     */
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    /** Controls whether the consumer loop should continue running. */
    private volatile boolean running = true;

    /**
     * Initializes the DLQ consumer after application startup.
     * Subscribes to the DLQ topic and starts a background poll loop on a virtual thread.
     *
     * @param event Quarkus startup lifecycle event
     */
    public void initialize(@Observes StartupEvent event) {
        LOGGER.info("### INIT DLQ CONSUMER");
        consumer.subscribe(Collections.singletonList(DLQ_TOPIC));

        executor.submit(() -> {
            while (running) {
                try {
                    var records = consumer.poll(Duration.ofSeconds(1));

                    for (var record : records) {
                        executor.submit(() -> processDlqRecord(record));
                    }

                } catch (Exception e) {
                    LOGGER.error("DLQ consumer error: " + e.getMessage(), e);
                }
            }
        });
    }

    /**
     * Processes a single DLQ message.
     *
     * <p>Logs full diagnostic information including:
     * <ul>
     *   <li>Topic, partition, offset</li>
     *   <li>Record key</li>
     *   <li>Transaction ID inside the event</li>
     *   <li>All Kafka message headers</li>
     * </ul>
     *
     * @param record the Kafka record from the DLQ
     */
    private void processDlqRecord(ConsumerRecord<String, TransactionCanceledEvent> record) {

        TransactionCanceledEvent event = record.value();

        LOGGER.warn("""
                ===== DLQ EVENT DETECTED =====
                Topic       : %s
                Partition   : %d
                Offset      : %d
                Key         : %s
                Tx ID       : %s
                Headers:
                %s
                ==================================
                """.formatted(
                record.topic(),
                record.partition(),
                record.offset(),
                record.key(),
                event.getTransactionId(),
                extractHeaders(record)
        ));
    }

    /**
     * Extracts all Kafka headers from the DLQ record and formats them for logging.
     *
     * @param record the DLQ Kafka record
     * @return formatted string containing all header key-value pairs
     */
    private String extractHeaders(ConsumerRecord<String, ?> record) {
        StringBuilder sb = new StringBuilder();
        record.headers().forEach(h ->
                sb.append("   - ").append(h.key()).append(": ")
                        .append(new String(h.value())).append("\n")
        );
        return sb.toString();
    }

    /**
     * Gracefully stops the DLQ consumer.
     * Intended for use during application shutdown.
     */
    public void terminate() {
        running = false;
        try {
            consumer.wakeup();
        } catch (Exception ignored) {}

        executor.shutdown();
        LOGGER.info("### DLQ consumer terminated.");
    }
}