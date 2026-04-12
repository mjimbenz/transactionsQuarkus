package org.dtex.transactions.infrastructure.kafka.config;

import com.dtex.transactions.events.TransactionCanceledEvent;
import com.dtex.transactions.events.TransactionCreatedEvent;
import io.confluent.kafka.serializers.AbstractKafkaSchemaSerDeConfig;
import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import io.confluent.kafka.serializers.KafkaAvroDeserializerConfig;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import jakarta.inject.Singleton;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Properties;

/**
 * Kafka configuration class responsible for producing Kafka Producer and Consumer beans.
 *
 * <p>This class sets up:
 * <ul>
 *     <li>A producer for TransactionCreatedEvent (named "producer")</li>
 *     <li>A consumer for TransactionCanceledEvent (named "consumer")</li>
 *     <li>A DLQ producer for failed cancellation events (named "dlq-producer")</li>
 *     <li>A DLQ consumer to read messages from the dead-letter queue (named "dlq-consumer")</li>
 * </ul>
 *
 * <p>All producers and consumers use Confluent Avro serializers/deserializers and
 * communicate with the configured Schema Registry.
 *
 * <p>Topics conform to the following standards:
 * <ul>
 *     <li>transactions-created</li>
 *     <li>transactions-canceled</li>
 *     <li>transactions-canceled-dlq</li>
 * </ul>
 *
 * <p>Important notes:
 * <ul>
 *     <li>Schema Registry URL and Kafka bootstrap server are externalized via MicroProfile config.</li>
 *     <li>AUTO_REGISTER_SCHEMAS is enabled so schemas can be registered automatically on first use.</li>
 *     <li>Different client IDs and consumer groups ensure proper client isolation.</li>
 * </ul>
 */
@Singleton
public class KafkaConfiguration {

    @ConfigProperty(name = "kafka.bootstrap.servers")
    String bootstrapServer;

    @ConfigProperty(name = "schema.registry.url")
    String registry_url;

    /**
     * Creates the Kafka producer for TransactionCreatedEvent messages.
     *
     * <p>This producer:
     * <ul>
     *     <li>Uses Avro serialization</li>
     *     <li>Registers schemas automatically if missing</li>
     *     <li>Compresses payloads using LZ4</li>
     * </ul>
     *
     * @return configured KafkaProducer instance
     */
    @Produces
    @Named("producer")
    public Producer<String, TransactionCreatedEvent> createdEventProducer() {

        Properties props = new Properties();

        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, KafkaAvroSerializer.class.getName());

        props.put(AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG, registry_url);
        props.put(AbstractKafkaSchemaSerDeConfig.AUTO_REGISTER_SCHEMAS, true);
        props.put(AbstractKafkaSchemaSerDeConfig.USE_LATEST_VERSION, true);

        props.put(ProducerConfig.ACKS_CONFIG, "1");
        props.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, 32768);
        props.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "lz4");

        return new KafkaProducer<>(props);
    }

    /**
     * Creates the Kafka consumer for TransactionCanceledEvent messages.
     *
     * <p>This consumer:
     * <ul>
     *     <li>Uses Avro deserialization with SpecificRecord</li>
     *     <li>Disables auto-commit to enable manual offset control</li>
     *     <li>Joins consumer group "transactions-canceled-cg-01"</li>
     * </ul>
     *
     * @return configured KafkaConsumer instance
     */
    @Produces
    @Named("consumer")
    public Consumer<String, TransactionCanceledEvent> createdCanceledEventConsumer() {

        Properties props = new Properties();

        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class.getName());

        props.put(AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG, registry_url);
        props.put(AbstractKafkaSchemaSerDeConfig.AUTO_REGISTER_SCHEMAS, true);
        props.put(AbstractKafkaSchemaSerDeConfig.USE_LATEST_VERSION, true);

        props.put(ConsumerConfig.GROUP_ID_CONFIG, "transactions-canceled-cg-01");
        props.put(ConsumerConfig.CLIENT_ID_CONFIG, "transactions-canceled-" + getHostname());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, "500");

        props.putIfAbsent(KafkaAvroDeserializerConfig.SPECIFIC_AVRO_READER_CONFIG, true);

        return new KafkaConsumer<>(props);
    }

    /**
     * DLQ producer for failed TransactionCanceledEvent messages.
     *
     * <p>This producer:
     * <ul>
     *     <li>Uses Avro serialization</li>
     *     <li>Automatically registers schemas (useful during initial deployment)</li>
     *     <li>Compresses messages via LZ4</li>
     *     <li>Uses ACKS=all for higher delivery guarantees</li>
     * </ul>
     *
     * @return KafkaProducer instance for DLQ messages
     */
    @Produces
    @Named("dlq-producer")
    public Producer<String, TransactionCanceledEvent> canceledEventDlqProducer() {

        Properties props = new Properties();

        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, KafkaAvroSerializer.class.getName());

        props.put(AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG, registry_url);
        props.put(AbstractKafkaSchemaSerDeConfig.AUTO_REGISTER_SCHEMAS, true);
        props.put(AbstractKafkaSchemaSerDeConfig.USE_LATEST_VERSION, true);

        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, 32768);
        props.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "lz4");

        return new KafkaProducer<>(props);
    }

    /**
     * DLQ consumer for monitoring and debugging failed cancellation events.
     *
     * <p>This consumer:
     * <ul>
     *     <li>Reads from the DLQ topic using Avro deserialization</li>
     *     <li>Runs under a dedicated consumer group</li>
     *     <li>Auto commits offsets since DLQ is read-only</li>
     * </ul>
     *
     * @return configured KafkaConsumer for DLQ events
     */
    @Produces
    @Named("dlq-consumer")
    public Consumer<String, TransactionCanceledEvent> dlqConsumer() {

        Properties props = new Properties();

        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class.getName());

        props.put(AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG, registry_url);
        props.put(KafkaAvroDeserializerConfig.SPECIFIC_AVRO_READER_CONFIG, true);

        props.put(ConsumerConfig.GROUP_ID_CONFIG, "transactions-canceled-dlq-cg-01");
        props.put(ConsumerConfig.CLIENT_ID_CONFIG, "transactions-canceled-dlq-" + getHostname());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, true);

        return new KafkaConsumer<>(props);
    }

    /**
     * Returns the hostname to use in Kafka client IDs.
     *
     * @return hostname or "Unknown" if resolution fails
     */
    private String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "Unknown";
        }
    }
}