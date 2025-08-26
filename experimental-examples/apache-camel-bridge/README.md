# Apache Camel Bridge Setup (Experimental - Not Working)

⚠️ **EXPERIMENTAL**: This setup attempts to use Apache Camel Kafka Connect to bridge messages from NATS to Kafka, but it is **not currently working**. This is included for educational purposes and troubleshooting reference.

## Architecture

- **NATS Jetstream**: Low-latency messaging (port 14222)
- **Redpanda Kafka**: Durable data storage (port 19092)
- **Apache Camel Kafka Connect**: Enterprise integration framework
- **Kafka UI**: Web interface for monitoring (port 18084)

## Quick Start

### Prerequisites
- Docker and Docker Compose (or podman)
- NATS CLI (`nats` command)
- Internet connection (for downloading plugins)
- **Note**: This example is experimental and may not work as expected

### Setup

1. **Download plugins and start services**:
   ```bash
   make test
   ```

2. **Manual setup**:
   ```bash
   make setup    # Download Apache Camel connector
   make up       # Start services
   make send-messages
   make check-messages
   ```

## Services

| Service | URL | Description |
|---------|-----|-------------|
| NATS | localhost:14222 | NATS server |
| NATS Monitoring | http://localhost:18222 | NATS monitoring UI |
| Kafka | localhost:19092 | Kafka broker |
| Kafka Connect | http://localhost:18083 | Kafka Connect REST API |
| Kafka UI | http://localhost:18084 | Kafka management UI |

## Testing

### Manual Testing

1. **Publish to NATS**:
   ```bash
   make send-messages
   ```

2. **Check Kafka messages**:
   ```bash
   make check-messages
   ```

3. **List topics**:
   ```bash
   docker exec redpanda rpk topic list
   ```

### Automated Testing

```bash
make test
```

## Monitoring

- **Kafka UI**: http://localhost:18084
- **Kafka Connect**: http://localhost:18083
- **NATS Monitoring**: http://localhost:18222

## Cleanup

```bash
make down
```

## How It Works

1. **NATS**: Receives sensor data messages on `sensor.readings` subject
2. **Apache Camel**: Kafka Connect connector subscribes to NATS, forwards messages to Kafka
3. **Kafka**: Stores messages in `sensor_readings_camel` topic
4. **Kafka UI**: Provides web interface for monitoring topics and messages

## Message Flow

```
Sensor Data → NATS (sensor.readings) → Apache Camel → Kafka (sensor_readings_camel)
```

## Advantages of Apache Camel

- **Enterprise Ready**: Mature, battle-tested integration framework
- **Extensive Ecosystem**: Hundreds of connectors and components
- **Kafka Connect Native**: Built specifically for Kafka Connect
- **Production Proven**: Used in enterprise environments worldwide
- **Flexible**: Supports complex routing and transformation logic

## Configuration

The connector is configured via `connector-config.json`:

```json
{
  "name": "nats-to-kafka-connector",
  "config": {
    "connector.class": "org.apache.camel.kafkaconnector.natssource.CamelNatssourceSourceConnector",
    "tasks.max": "1",
    "camel.kamelet.nats-source.servers": "nats://nats-server:4222",
    "camel.kamelet.nats-source.topic": "sensor.readings",
    "kafka.topic": "sensor_readings_camel"
  }
}
```

## Troubleshooting

### Check Connector Status
```bash
curl http://localhost:18083/connectors/nats-to-kafka-connector/status
```

### Check Connector Logs
```bash
docker logs camel-kafka-connect
```

### Restart Connector
```bash
curl -X POST http://localhost:18083/connectors/nats-to-kafka-connector/restart
```

This setup demonstrates using Apache Camel Kafka Connect for enterprise-grade message bridging from NATS to Kafka. However, this implementation is experimental and may require additional configuration or troubleshooting to work properly.

