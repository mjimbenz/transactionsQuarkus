package org.dtex.transactions.service.messaging;

import com.dtex.transactions.events.TransactionCanceledEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.transaction.Transactional;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.service.TransactionService;
import org.jboss.logging.Logger;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

/**
 * Kafka consumer responsible for processing TransactionCanceledEvent messages.
 *
 * <p><b>Loom-safe architecture:</b>
 * <ul>
 *   <li>Only one thread interacts with the KafkaConsumer (poll + commit)</li>
 *   <li>Message processing is delegated to virtual threads for high concurrency</li>
 *   <li>Failed processing results in messages being routed to a Dead Letter Queue (DLQ)</li>
 * </ul>
 *
 * <p>This service ensures safe, parallel, and isolated processing of each record while
 * maintaining KafkaConsumer thread-safety requirements.
 */
@ApplicationScoped
public class TransactionConsumerKafkaService {

    private static final Logger LOGGER = Logger.getLogger(TransactionConsumerKafkaService.class);

    /** Virtual-thread executor: each message is processed in its own lightweight fiber. */
    private final ExecutorService workerPool = Executors.newVirtualThreadPerTaskExecutor();

    @Inject
    TransactionService service;

    /** Main Kafka consumer (must only be accessed from the poll thread). */
    @Inject
    @Named("consumer")
    Consumer<String, TransactionCanceledEvent> consumer;

    /** Producer for sending failed messages to the DLQ topic. */
    @Inject
    @Named("dlq-producer")
    Producer<String, TransactionCanceledEvent> dlqProducer;

    /** Controls shutdown of the consumer loop. */
    private volatile boolean running = true;

    private static final String INPUT_TOPIC = "transactions-canceled";
    private static final String DLQ_TOPIC = "transactions-canceled-dlq";

    /**
     * Initializes the Kafka consumer on application startup.
     * Subscribes to the input topic and starts the main poll loop on a virtual thread.
     *
     * @param event Startup event triggered by Quarkus
     */
    public void initialize(@Observes StartupEvent event) {
        LOGGER.info("🚀 Starting Kafka consumer for: " + INPUT_TOPIC);

        consumer.subscribe(Collections.singletonList(INPUT_TOPIC));

        Thread.ofVirtual().start(this::mainLoop);
    }

    /**
     * Main Kafka consumer loop.
     *
     * <p>Responsibilities:
     * <ul>
     *   <li>Polls messages from Kafka</li>
     *   <li>Dispatches processing tasks to virtual threads</li>
     *   <li>Waits for all tasks to complete using CompletableFuture</li>
     *   <li>Commits offsets safely from this thread only</li>
     * </ul>
     *
     * <p>This pattern preserves KafkaConsumer thread-safety while maximizing concurrency.
     */
    private void mainLoop() {
        LOGGER.info("✅ Kafka main loop active.");

        while (running) {
            try {
                var records = consumer.poll(Duration.ofSeconds(1));

                if (records.isEmpty()) continue;

                LOGGER.infof("📦 Received %d messages", records.count());

                // Convert Iterable → List explicitly (Kafka may return Iterable depending on version)
                var iterable = records.records(INPUT_TOPIC);
                List<ConsumerRecord<String, TransactionCanceledEvent>> topicRecords = new ArrayList<>();
                iterable.forEach(topicRecords::add);

                // Parallel message processing using Loom + CompletableFuture
                List<CompletableFuture<Void>> futures = topicRecords.stream()
                        .map(record ->
                                CompletableFuture.runAsync(() -> processRecordSafely(record), workerPool)
                        )
                        .toList();

                // Wait for all tasks without blocking platform threads
                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

                // Only the poll thread should commit offsets
                consumer.commitAsync();
                LOGGER.info("✅ Offsets committed.");

            } catch (Exception e) {
                LOGGER.error("❌ Error in Kafka main loop: " + e.getMessage(), e);
            }
        }

        LOGGER.info("🛑 Kafka consumer loop terminated.");
    }

    /**
     * Wrapper for safe record processing.
     *
     * <p>Catches any exception thrown by the business logic and forwards the record to the DLQ.
     *
     * @param record the Kafka record to process
     */
    private void processRecordSafely(ConsumerRecord<String, TransactionCanceledEvent> record) {
        try {
            processCancellation(record);
        } catch (Exception e) {
            LOGGER.error("❌ Error processing record. Sending to DLQ. Reason: " + e.getMessage(), e);
            sendToDLQ(record);
        }
    }

    /**
     * Business logic for processing a cancellation event.
     *
     * <pThis method is transactional and executed inside a virtual thread.
     * Any exception will cause the record to be sent to the DLQ.
     *
     * @param event Kafka record containing the cancellation event
     */
    @Transactional
    void processCancellation(ConsumerRecord<String, TransactionCanceledEvent> event) {

        TransactionCanceledEvent tEvent = event.value();

        LOGGER.infof("🔄 Cancelling transaction id=%s", tEvent.getTransactionId());

        Transaction transaction = service.getById(tEvent.getTransactionId());
        service.cancel(transaction.getTransactionId());

        LOGGER.infof("✅ Transaction cancelled successfully. id=%s",
                tEvent.getTransactionId());
    }

    /**
     * Sends a failed message to the DLQ topic.
     *
     * <p>Includes diagnostic headers for observability:
     * <ul>
     *   <li>Original topic</li>
     *   <li>Partition</li>
     *   <li>Offset</li>
     *   <li>Timestamp of error</li>
     * </ul>
     *
     * @param record the failed Kafka record
     */
    private void sendToDLQ(ConsumerRecord<String, TransactionCanceledEvent> record) {
        try {
            ProducerRecord<String, TransactionCanceledEvent> dlqRecord =
                    new ProducerRecord<>(DLQ_TOPIC, record.key(), record.value());

            dlqRecord.headers()
                    .add("original-topic", INPUT_TOPIC.getBytes())
                    .add("partition", String.valueOf(record.partition()).getBytes())
                    .add("offset", String.valueOf(record.offset()).getBytes())
                    .add("timestamp", String.valueOf(System.currentTimeMillis()).getBytes());

            dlqProducer.send(dlqRecord);

            LOGGER.warnf("📤 Sent message to DLQ for tx=%s",
                    record.value().getTransactionId());

        } catch (Exception e) {
            LOGGER.error("🔥 Failed to send message to DLQ: " + e.getMessage(), e);
        }
    }

    /**
     * Gracefully stops the Kafka consumer loop.
     * Intended for application shutdown or administrative control.
     */
    public void terminate() {
        LOGGER.info("🛑 Shutting down TransactionConsumerKafkaService...");

        running = false;

        try { consumer.wakeup(); } catch (Exception ignored) {}

        workerPool.shutdown();

        LOGGER.info("✅ Shutdown complete.");
    }
}