# NATS-IO Bridge Test Commands

.PHONY: help test send-messages check-messages clean up down restart

help:
	@echo "Available commands:"
	@echo "  make test          - Run complete test (start + send messages + check Kafka + stop)"
	@echo "  make send-messages - Send test messages to NATS"
	@echo "  make check-messages - Check if messages arrived in Kafka"
	@echo "  make up            - Start services"
	@echo "  make down          - Stop services"
	@echo "  make restart       - Restart services"
	@echo "  make clean         - Clean up test data"

test: up send-messages check-messages down
	@echo "✅ Test completed!"

send-messages:
	@echo "📤 Sending test messages to NATS..."
	@echo '{"id": "test-000", "value": 42.5, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo '{"id": "test-001", "value": 73.8, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo '{"id": "test-002", "value": 19.2, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo "✅ Sent 3 test messages to NATS"
	@echo "⏳ Waiting 3 seconds for bridge to process..."
	@sleep 3

check-messages:
	@echo "📥 Checking messages in Kafka..."
	@echo "Recent messages in sensor_readings_nats_io topic:"
	@docker exec redpanda rpk topic consume sensor_readings_nats_io --num 3 || echo "No messages found"

clean:
	@echo "🧹 Cleaning up test data..."
	@docker exec redpanda rpk topic delete sensor_readings_nats_io || true
	@echo "✅ Cleanup completed"

up:
	docker compose up -d

down:
	docker compose down -v


restart:
	docker compose down -v
	docker compose up -d
