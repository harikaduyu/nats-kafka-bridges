# Arroyo Stream Processing Bridge

A modern, SQL-based stream processing pipeline using Arroyo to bridge NATS and Kafka. This approach leverages Arroyo's declarative SQL interface for real-time data transformation and enrichment.

## Architecture

- **NATS JetStream**: Low-latency messaging with persistence (port 14222)
- **Arroyo**: Modern Rust-based stream processing engine
- **Redpanda Kafka**: Durable data storage (port 19092)
- **PostgreSQL**: Arroyo's metadata store
- **Kafka UI**: Web interface for monitoring (port 18080)

## Quick Start

### Prerequisites
- Docker and Docker Compose (or podman)
- NATS CLI (`nats` command)
- Make (for automation)

### Setup

1. **Start the services**:
   ```bash
   make up
   ```

2. **Deploy the pipeline**:
   ```bash
   make deploy
   ```

3. **Test the setup**:
   ```bash
   make test
   ```

## Services

| Service | URL | Description |
|---------|-----|-------------|
| NATS | localhost:14222 | NATS JetStream server |
| Arroyo | http://localhost:5115 | Arroyo web UI |
| Kafka | localhost:19092 | Kafka broker |
| Kafka UI | http://localhost:18080 | Kafka management UI |
| PostgreSQL | localhost:5432 | Arroyo metadata store |

## Pipeline Configuration

The bridge is configured using SQL DDL statements in `pipeline.sql`:

```sql
-- NATS source table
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

-- Kafka sink table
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
    type = 'sink'
);

-- Streaming pipeline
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
```

## Features

- **SQL-Based**: Declarative pipeline definition using SQL
- **Real-time Processing**: Stream processing with low latency
- **Data Enrichment**: Built-in message transformation and alerting
- **Production Ready**: Robust stream processing engine
- **Scalable**: Horizontal scaling capabilities
- **Monitoring**: Integrated web UI for pipeline monitoring

## Message Flow

```
Sensor Data → NATS (sensor.readings) → Arroyo Pipeline → Kafka (sensor_readings_arroyo)
```

## Use Cases

- Real-time data transformation
- Stream processing with business logic
- Data enrichment and alerting
- Complex event processing
- Analytics pipelines

## Monitoring

- **Arroyo UI**: http://localhost:5115
- **Kafka UI**: http://localhost:18080

## Cleanup

```bash
make down
```

## Advantages of Arroyo

- **Modern**: Rust-based, high-performance stream processing
- **SQL Interface**: Familiar SQL syntax for stream processing
- **Lightweight**: Efficient resource usage
- **Developer Friendly**: Easy to understand and maintain
- **Production Ready**: Built for real-world deployments
