-- Arroyo NATS to Kafka Bridge Pipeline
-- Based on Arroyo documentation: https://doc.arroyo.dev/connectors/overview

-- Create NATS source table
CREATE TABLE nats_source (
    id TEXT NOT NULL,
    value DOUBLE NOT NULL,
    timestamp BIGINT NOT NULL,
    test BOOLEAN NOT NULL
) WITH (
    connector = 'nats',
    servers = 'nats-server:4222',
    subject = 'sensor.readings',
    format = 'json',
    type = 'source'
);

-- Create Kafka sink table
CREATE TABLE kafka_sink (
    id TEXT NOT NULL,
    value DOUBLE NOT NULL,
    timestamp BIGINT NOT NULL,
    test BOOLEAN NOT NULL,
    processed BOOLEAN NOT NULL,
    processor TEXT NOT NULL,
    processing_latency BIGINT NOT NULL,
    alert TEXT
) WITH (
    connector = 'kafka',
    bootstrap_servers = 'redpanda:29092',
    topic = 'sensor_readings_arroyo',
    format = 'json',
    type = 'sink',
    'sink.timestamp_field' = 'timestamp',
    'sink.key_field' = 'id'
);

-- Create the streaming pipeline
INSERT INTO kafka_sink
SELECT 
    id,
    value,
    timestamp,
    test,
    true as processed,
    'arroyo' as processor,
    EXTRACT(EPOCH FROM NOW()) * 1000 - timestamp as processing_latency,
    CASE 
        WHEN value > 50.0 THEN 'HIGH_VALUE'
        WHEN value < 10.0 THEN 'LOW_VALUE'
        ELSE NULL
    END as alert
FROM nats_source;
