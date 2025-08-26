# Custom Python NATS to Kafka Bridge

A lightweight, custom implementation of a NATS to Kafka bridge using Python. This is ideal for scenarios requiring custom logic or when you need full control over the bridging process.

## Quick Start

1. **Start services**:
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

## What's Included

- **NATS JetStream**: Low-latency messaging with persistence (port 14222)
- **Redpanda Kafka**: Durable data storage (port 19092)
- **Python Bridge**: Custom Python application forwarding messages from NATS to Kafka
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
make down
```

## Features

- **Custom Logic**: Full control over message processing and transformation
- **Lightweight**: Minimal resource footprint
- **Easy to Extend**: Simple Python codebase for custom requirements
- **Docker Ready**: Containerized for easy deployment
- **Automated Testing**: Complete test suite with Makefile

## Use Cases

- Custom message transformation
- Business logic integration
- Prototyping and experimentation
- Specific integration requirements

This setup demonstrates the core concept: using NATS for low-latency edge messaging and Kafka for durable data storage, with custom processing logic in between.
