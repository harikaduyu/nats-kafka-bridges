# Apache Flink NATS to Kafka Bridge Test Commands

.PHONY: help test send-messages consume-messages clean up down restart setup build deploy

help:
	@echo "Available commands:"
	@echo "  make up              - Start Flink bridge services"
	@echo "  make down            - Stop services"
	@echo "  make restart         - Restart services"
	@echo "  make build           - Build Flink application in Docker"
	@echo "  make setup           - Create Kafka topic"
	@echo "  make deploy          - Deploy Flink job"
	@echo "  make test            - Run complete test (up + build + setup + deploy + send messages + consume + down)"
	@echo "  make send-messages   - Send test messages to NATS"
	@echo "  make consume-messages - Check if messages arrived in Kafka"
	@echo "  make clean           - Clean up test data"
	@echo "  make clean-all       - Clean up everything including JAR volume"

test: up build setup deploy send-messages consume-messages down
	@echo "✅ Test completed!"

send-messages:
	@echo "📤 Sending test messages to NATS..."
	@echo '{"id": "test-001", "value": 42.5, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo '{"id": "test-002", "value": 73.8, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo '{"id": "test-003", "value": 19.2, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo "✅ Sent 3 test messages to NATS"
	@echo "⏳ Waiting 5 seconds for Flink to process..."
	@sleep 5

consume-messages:
	@echo "📥 Checking messages in Kafka..."
	@echo "Recent messages in sensor_readings_flink topic:"
	@docker exec redpanda rpk topic consume sensor_readings_flink --num 3 || echo "No messages found"

clean:
	@echo "🧹 Cleaning up test data..."
	@docker exec redpanda rpk topic delete sensor_readings_flink || true
	@echo "✅ Cleanup completed"

clean-all:
	@echo "🧹 Cleaning up everything including JAR volume..."
	@docker compose down -v
	@docker volume rm apache-flink-bridge_flink-jar 2>/dev/null || true
	@echo "✅ Complete cleanup finished"

up:
	docker compose up -d
	@sleep 5

down:
	docker compose down -v

restart:
	docker compose down -v
	docker compose up -d
	@sleep 15

setup:
	@echo "📋 Creating Kafka topic..."
	@docker exec redpanda rpk topic create sensor_readings_flink --partitions 3 --replicas 1 2>/dev/null || true
	@echo "✅ Topic created (or already exists)"

build:
	@echo "🔨 Building Flink application in Docker..."
	@docker compose --profile build up flink-builder
	@docker compose --profile build down
	@echo "✅ Build completed"

deploy:
	@echo "🚀 Deploying Flink job..."
	@docker exec flink flink run -c com.nats2kafka.flink.NatsToKafkaBridge /opt/flink/usrlib/flink-bridge-1.0.0.jar
	@echo "✅ Job deployed"
