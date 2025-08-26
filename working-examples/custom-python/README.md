# Working NATS to Kafka Bridge

This is the **recommended starting point** - a clean, working implementation of a NATS to Kafka bridge.

## Quick Start

1. **Start services**:
   ```bash
   ./start.sh
   ```

2. **Test the setup**:
   ```bash
   make test
   ```

3. **Send test messages**:
   ```bash
   make send-messages
   ```

## What's Included

- **NATS Server**: Low-latency messaging (port 14222)
- **Redpanda Kafka**: Durable data storage (port 19092)
- **Python Bridge**: Forwards messages from NATS to Kafka
- **Kafka UI**: Web interface for monitoring (port 18084)

## Message Flow

```
Sensor Data → NATS (sensor.readings) → Python Bridge → Kafka (sensor_readings_python)
```

## Monitoring

- **Kafka UI**: http://localhost:18084
- **NATS Monitoring**: http://localhost:18222

## Cleanup

```bash
docker-compose down
docker volume rm nats2kafka_nats-data
```

This setup demonstrates the core concept: using NATS for low-latency edge messaging and Kafka for durable data storage.
