package com.nats2kafka.flink;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.flink.api.common.functions.MapFunction;
import org.apache.flink.api.common.serialization.SimpleStringSchema;
import org.apache.flink.connector.kafka.sink.KafkaRecordSerializationSchema;
import org.apache.flink.connector.kafka.sink.KafkaSink;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.streaming.api.functions.source.SourceFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

public class NatsToKafkaBridge {
    private static final Logger LOG = LoggerFactory.getLogger(NatsToKafkaBridge.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        // Create Flink execution environment
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();

        // Create NATS source
        DataStream<String> natsStream = env.addSource(new NatsSourceFunction());

        // Transform and enrich messages
        DataStream<String> enrichedStream = natsStream.map(new MessageEnricher());

        // Create Kafka sink
        KafkaSink<String> kafkaSink = KafkaSink.<String>builder()
                .setBootstrapServers("redpanda:29092")
                .setRecordSerializer(KafkaRecordSerializationSchema.builder()
                        .setTopic("sensor_readings_flink")
                        .setValueSerializationSchema(new SimpleStringSchema())
                        .build())
                .build();

        // Send to Kafka
        enrichedStream.sinkTo(kafkaSink);

        // Execute the job
        LOG.info("Starting NATS to Kafka Flink Bridge...");
        env.execute("NATS to Kafka Bridge");
    }

    /**
     * Custom source function to read from NATS
     */
    public static class NatsSourceFunction implements SourceFunction<String> {
        private final AtomicBoolean running = new AtomicBoolean(true);
        private io.nats.client.Connection natsConnection;

        @Override
        public void run(SourceContext<String> ctx) throws Exception {
            try {
                // Connect to NATS
                natsConnection = io.nats.client.Nats.connect("nats://nats-server:4222");
                LOG.info("Connected to NATS server");

                // Subscribe to sensor readings
                io.nats.client.Subscription subscription = natsConnection.subscribe("sensor.readings");
                LOG.info("Subscribed to sensor.readings");

                // Process messages
                while (running.get()) {
                    try {
                        io.nats.client.Message message = subscription.nextMessage(1000); // 1 second timeout
                        if (message != null) {
                            String data = new String(message.getData(), StandardCharsets.UTF_8);
                            LOG.info("Received message: {}", data);
                            ctx.collect(data);
                        }
                    } catch (InterruptedException e) {
                        LOG.warn("NATS subscription interrupted");
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            } catch (Exception e) {
                LOG.error("Error in NATS source: ", e);
                throw e;
            } finally {
                if (natsConnection != null) {
                    try {
                        natsConnection.close();
                    } catch (InterruptedException e) {
                        LOG.warn("Interrupted while closing NATS connection");
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }

        @Override
        public void cancel() {
            running.set(false);
            if (natsConnection != null) {
                try {
                    natsConnection.close();
                } catch (InterruptedException e) {
                    LOG.warn("Interrupted while closing NATS connection");
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    /**
     * Message enricher that adds processing metadata
     */
    public static class MessageEnricher implements MapFunction<String, String> {
        @Override
        public String map(String value) throws Exception {
            try {
                // Parse JSON
                JsonNode jsonNode = objectMapper.readTree(value);
                
                // Add processing metadata
                ((com.fasterxml.jackson.databind.node.ObjectNode) jsonNode)
                        .put("processed", true)
                        .put("processor", "flink")
                        .put("processing_timestamp", System.currentTimeMillis());

                // Add alert logic
                if (jsonNode.has("value")) {
                    double sensorValue = jsonNode.get("value").asDouble();
                    if (sensorValue > 50.0) {
                        ((com.fasterxml.jackson.databind.node.ObjectNode) jsonNode).put("alert", "HIGH_VALUE");
                    } else if (sensorValue < 10.0) {
                        ((com.fasterxml.jackson.databind.node.ObjectNode) jsonNode).put("alert", "LOW_VALUE");
                    }
                }

                return objectMapper.writeValueAsString(jsonNode);
            } catch (Exception e) {
                LOG.error("Error enriching message: {}", value, e);
                return value; // Return original message if enrichment fails
            }
        }
    }
}
