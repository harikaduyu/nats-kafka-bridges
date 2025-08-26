#!/bin/bash

echo "📦 Setting up Apache Camel NATS connector..."

# Create plugins directory
mkdir -p plugins

# Download Apache Camel NATS Source Connector
echo "⬇️  Downloading Apache Camel NATS Source Connector..."
curl -L -o plugins/camel-nats-source-kafka-connector-0.8.0.jar \
  https://repo1.maven.org/maven2/org/apache/camel/kafkaconnector/camel-nats-source-kafka-connector/0.8.0/camel-nats-source-kafka-connector-0.8.0.jar

# Download Apache Camel Core
echo "⬇️  Downloading Apache Camel Core..."
curl -L -o plugins/camel-core-3.20.2.jar \
  https://repo1.maven.org/maven2/org/apache/camel/camel-core/3.20.2/camel-core-3.20.2.jar

# Download Apache Camel NATS Component
echo "⬇️  Downloading Apache Camel NATS Component..."
curl -L -o plugins/camel-nats-3.20.2.jar \
  https://repo1.maven.org/maven2/org/apache/camel/camel-nats/3.20.2/camel-nats-3.20.2.jar

# Download NATS Java Client
echo "⬇️  Downloading NATS Java Client..."
curl -L -o plugins/nats-2.16.14.jar \
  https://repo1.maven.org/maven2/io/nats/jnats/2.16.14/jnats-2.16.14.jar

echo "✅ Apache Camel NATS connector setup complete!"
echo "📁 Plugins downloaded to: ./plugins/"
