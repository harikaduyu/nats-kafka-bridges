# Apache Flink NATS to Kafka Bridge (Experimental - Not Working)

⚠️ **EXPERIMENTAL**: This setup attempts to use Apache Flink to bridge messages from NATS to Kafka, but it is **not currently working**. This is included for educational purposes and troubleshooting reference.

## Architecture

```
NATS (sensor.readings) → Apache Flink → Kafka (sensor_readings_flink)
```

### Components

- **NATS Server**: Message source with JetStream enabled
- **Apache Flink**: Stream processing engine with JobManager and TaskManager
- **Redpanda**: Kafka-compatible message broker
- **Kafka UI**: Web interface for monitoring Kafka topics

## Features

- **Real-time streaming**: Continuous processing of NATS messages
- **Data enrichment**: Adds processing metadata and alert logic
- **Fault tolerance**: Flink's checkpointing and recovery mechanisms
- **Scalability**: Horizontal scaling with multiple TaskManagers
- **Monitoring**: Flink Web UI and Kafka UI for observability

## Quick Start

### Prerequisites

- Docker and Docker Compose (or podman)
- NATS CLI (for sending test messages)
- **Note**: This example is experimental and may not work as expected

**Note**: Maven is no longer required on the host system as the Flink application is built inside a Docker container.

### Running the Bridge

1. **Start all services:**
   ```bash
   make up
   ```

2. **Build the Flink application:**
   ```bash
   make build
   ```
   This will build the JAR file inside a Docker container and store it in a Docker volume.

3. **Create Kafka topic:**
   ```bash
   make setup
   ```

4. **Deploy the Flink job:**
   ```bash
   make deploy
   ```

5. **Send test messages:**
   ```bash
   make send-messages
   ```

6. **Check results:**
   ```bash
   make consume-messages
   ```

### Complete Test

Run the entire pipeline test:
```bash
make test
```

This will:
1. Start all services
2. Build the Flink application
3. Create the Kafka topic
4. Deploy the Flink job
5. Send test messages
6. Consume and display results
7. Clean up

## Data Flow

### Input (NATS)
```json
{
  "id": "test-001",
  "value": 42.5,
  "timestamp": 1756198927000,
  "test": true
}
```

### Output (Kafka)
```json
{
  "id": "test-001",
  "value": 42.5,
  "timestamp": 1756198927000,
  "test": true,
  "processed": true,
  "processor": "flink",
  "processing_timestamp": 1756198927167
}
```

### Alert Logic

- **HIGH_VALUE**: When `value > 50.0`
- **LOW_VALUE**: When `value < 10.0`

## Service URLs

- **Flink Web UI**: http://localhost:18081
- **Kafka UI**: http://localhost:18084
- **NATS Server**: localhost:14222
- **Redpanda**: localhost:19092

## Configuration

### Environment Variables

- `NATS_URL`: NATS server connection string (default: `nats://nats-server:4222`)
- `KAFKA_BOOTSTRAP_SERVERS`: Kafka bootstrap servers (default: `redpanda:29092`)
- `NATS_SUBJECT`: NATS subject to subscribe to (default: `sensor.readings`)
- `KAFKA_TOPIC`: Kafka topic to write to (default: `sensor_readings_flink`)

### Flink Configuration

- **Checkpointing**: Enabled for fault tolerance
- **Parallelism**: Configurable per operator
- **State Backend**: File system for state storage

## Development

### Project Structure

```
flink-bridge/
├── src/main/java/com/nats2kafka/flink/
│   └── NatsToKafkaBridge.java    # Main Flink application
├── pom.xml                       # Maven dependencies
└── target/                       # Build artifacts
```

### Building

The application is built automatically using Docker:

```bash
make build
```

This uses a Maven Docker container to build the JAR file and stores it in a Docker volume that's shared with the Flink containers.

### Customization

To modify the data transformation logic, edit the `MessageEnricher` class in `NatsToKafkaBridge.java`.

## Troubleshooting

### Common Issues

1. **Flink job fails to start**: Check if NATS and Redpanda are running
2. **No messages in Kafka**: Verify the Flink job is deployed and running
3. **Build failures**: Ensure Maven and Java 11 are installed

### Logs

- **Flink JobManager**: `docker logs flink-jobmanager`
- **Flink TaskManager**: `docker logs flink-taskmanager`
- **NATS**: `docker logs nats-server`
- **Redpanda**: `docker logs redpanda`

## Comparison with Other Bridges

| Feature | Apache Flink | Arroyo | Custom Python |
|---------|-------------|--------|---------------|
| **Processing Model** | Stream processing | SQL DDL | Simple pass-through |
| **Data Transformation** | Java functions | SQL queries | Python code |
| **Fault Tolerance** | Checkpointing | Built-in | Manual |
| **Scalability** | Horizontal scaling | Auto-scaling | Limited |
| **Complexity** | Medium | Low | Low |
| **Performance** | High | High | Medium |

## Known Issues

- Docker networking issues between Flink JobManager and TaskManager
- JAR file manifest problems with standalone-job mode
- Complex setup compared to simpler alternatives

## License

This project is part of the NATS to Kafka bridge examples.
