# NATS-IO Bridge Setup

This setup uses the official NATS-IO NATS to Kafka bridge.

## Architecture

- **NATS Jetstream**: Low-latency messaging (port 4222)
- **Redpanda Kafka**: Durable data storage (port 9092)
- **NATS-IO Bridge**: Official bridge from NATS team
- **Kafka UI**: Web interface for monitoring (port 8080)

## Quick Start

### Prerequisites
- Docker and Docker Compose
- NATS CLI (`nats` command)

### Setup

1. **Start the services**:
   ```bash
   make up
   ```

2. **Test the setup**:
   ```bash
   make test
   ```

3. **Send test messages**:
   ```bash
   make send-messages
   ```

## Services

| Service | URL | Description |
|---------|-----|-------------|
| NATS | localhost:14222 | NATS server |
| NATS Monitoring | http://localhost:18222 | NATS monitoring UI |
| Kafka | localhost:19092 | Kafka broker |
| Kafka UI | http://localhost:18080 | Kafka management UI |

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

- **Kafka UI**: http://localhost:8080
- **NATS Monitoring**: http://localhost:8222

## Cleanup

```bash
make down
```

## How It Works

1. **NATS**: Receives sensor data messages on `sensor.readings` subject
2. **NATS-IO Bridge**: Subscribes to NATS, forwards messages to Kafka
3. **Kafka**: Stores messages in `sensor_readings_nats_io` topic
4. **Kafka UI**: Provides web interface for monitoring topics and messages

## Message Flow

```
Sensor Data → NATS (sensor.readings) → NATS-IO Bridge → Kafka (sensor_readings_nats_io)
```

## Advantages of NATS-IO Bridge

- **Official**: Maintained by the NATS team
- **Kubernetes Native**: Designed for Kubernetes deployments
- **Lightweight**: Minimal resource footprint
- **Reliable**: Production-tested bridge implementation

## Configuration

The bridge is configured via `nats-kafka-bridge.conf`:

```hcl
nats {
  servers = ["nats://nats-server:4222"]
}

kafka {
  brokers = ["redpanda:29092"]
}

bridge {
  mode = "nats-to-kafka"
  nats_subject = "sensor.readings"
  kafka_topic = "sensor_readings_nats_io"
}
```

This setup demonstrates using the official NATS-IO bridge for reliable message forwarding from NATS to Kafka.
