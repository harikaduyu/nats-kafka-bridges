# Apache Camel Bridge Test Commands

.PHONY: help test send-messages check-messages clean up down restart setup

help:
	@echo "Available commands:"
	@echo "  make setup         - Download Apache Camel connector plugins"
	@echo "  make test          - Run complete test (setup + start + send messages + check Kafka + stop)"
	@echo "  make send-messages - Send test messages to NATS"
	@echo "  make check-messages - Check if messages arrived in Kafka"
	@echo "  make up            - Start services"
	@echo "  make down          - Stop services"
	@echo "  make restart       - Restart services"
	@echo "  make clean         - Clean up test data"

test: setup up send-messages check-messages down
	@echo "✅ Test completed!"

setup:
	@echo "📦 Setting up Apache Camel connector..."
	@./setup-plugins.sh

send-messages:
	@echo "📤 Sending test messages to NATS..."
	@echo '{"id": "test-001", "value": 42.5, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo '{"id": "test-002", "value": 73.8, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo '{"id": "test-003", "value": 19.2, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo "✅ Sent 3 test messages to NATS"
	@echo "⏳ Waiting 5 seconds for bridge to process..."
	@sleep 5

check-messages:
	@echo "📥 Checking messages in Kafka..."
	@echo "Recent messages in sensor_readings_camel topic:"
	@docker exec redpanda rpk topic consume sensor_readings_camel --num 5 || echo "No messages found"

clean:
	@echo "🧹 Cleaning up test data..."
	@docker exec redpanda rpk topic delete sensor_readings_camel || true
	@echo "✅ Cleanup completed"

up:
	@echo "🚀 Starting Apache Camel Bridge services..."
	docker compose up -d
	@echo "⏳ Waiting for services to be ready..."
	@sleep 15
	@echo "📡 Setting up Kafka Connect connector..."
	@curl -X POST -H "Content-Type: application/json" --data @connector-config.json http://localhost:18083/connectors || echo "Connector setup failed or already exists"
	@echo "✅ Services started!"

down:
	@echo "🛑 Stopping services..."
	docker compose down -v
	@echo "✅ Services stopped!"

restart:
	@echo "🔄 Restarting services..."
	docker compose down -v
	docker compose up -d
	@echo "⏳ Waiting for services to be ready..."
	@sleep 15
	@echo "📡 Setting up Kafka Connect connector..."
	@curl -X POST -H "Content-Type: application/json" --data @connector-config.json http://localhost:18083/connectors || echo "Connector setup failed or already exists"
	@echo "✅ Services restarted!"

