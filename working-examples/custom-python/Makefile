# NATS to Kafka Bridge Test Commands

.PHONY: help test send-messages check-messages clean

help:
	@echo "Available commands:"
	@echo "  make test          - Run complete test (create topic + send messages + check Kafka)"
	@echo "  make send-messages - Send test messages to NATS"
	@echo "  make check-messages - Check if messages arrived in Kafka"
	@echo "  make clean         - Clean up test data"

test: up create-topic send-messages check-messages down
	@echo "✅ Test completed!"

send-messages:
	@echo "📤 Sending test messages to NATS..."
	@echo '{"id": "test-001", "value": 42.5, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo '{"id": "test-002", "value": 73.8, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo '{"id": "test-003", "value": 19.2, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo "✅ Sent 3 test messages to NATS"
	@echo "⏳ Waiting 3 seconds for bridge to process..."
	@sleep 3

check-messages:
	@echo "📥 Checking messages in Kafka..."
	@echo "Recent messages in sensor_readings_python topic:"
	@docker exec redpanda rpk topic consume sensor_readings_python --num 3 || echo "No messages found"

create-topic:
	@echo "📋 Creating Kafka topic..."
	@docker exec redpanda rpk topic create sensor_readings_python --partitions 3 --replicas 1 2>/dev/null || true
	@echo "✅ Topic created (or already exists)"

clean:
	@echo "🧹 Cleaning up test data..."
	@docker exec redpanda rpk topic delete sensor_readings_python || true
	@echo "✅ Cleanup completed"


up:
	docker compose up -d

down:
	docker compose down -v

restart:
	docker compose down -v
	docker compose up -d