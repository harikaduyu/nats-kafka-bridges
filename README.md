# NATS to Kafka Bridges

A comprehensive collection of examples demonstrating different approaches to bridge NATS and Kafka messaging systems. Includes official NATS-Kafka bridge, Arroyo stream processing pipelines, and custom Python implementations with Docker Compose setups.

## 🏗️ Architecture Overview

This repository contains multiple implementations for bridging NATS and Kafka messaging systems:

- **NATS.io Official Bridge**: Production-ready bridge using NATS.io's official Kafka connector
- **Arroyo Stream Processing**: Modern SQL-based stream processing pipeline
- **Custom Python Bridge**: Lightweight custom implementation for specific use cases

## 📁 Repository Structure

```
├── working-examples/
│   ├── nats-io-bridge/     # Official NATS-Kafka bridge
│   ├── arroyo-bridge/      # Arroyo stream processing pipeline
│   └── custom-python/      # Custom Python implementation
├── experimental-examples/  # Experimental implementations (not yet working)
└── docs/                   # Documentation and research
```

## 🚀 Quick Start

Each bridge implementation is self-contained with its own Docker Compose setup and Makefile. Choose the approach that best fits your needs:

### NATS.io Official Bridge
```bash
cd working-examples/nats-io-bridge
make test
```

### Arroyo Stream Processing
```bash
cd working-examples/arroyo-bridge
make test
```

### Custom Python Bridge
```bash
cd working-examples/custom-python
make test
```

## 🔧 Prerequisites

- Docker and Docker Compose (or podman for that matter, I use docker as an alias for podman)
- NATS CLI (for testing)
- Make (for automation)

## 📊 Comparison

| Approach | Complexity | Performance | Production Ready | Use Case |
|----------|------------|-------------|------------------|----------|
| NATS.io Official | Low | High | ✅ Yes | Simple forwarding |
| Arroyo | Medium | High | ✅ Yes | Stream processing |
| Custom Python | Low | Medium | ✅ Yes | Custom logic |

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [NATS.io](https://nats.io/) for the official Kafka bridge
- [Arroyo](https://arroyo.dev/) for the stream processing engine
- [Apache Kafka](https://kafka.apache.org/) for the distributed streaming platform
