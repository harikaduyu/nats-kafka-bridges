# Arroyo Bridge Test Commands

.PHONY: help test send-messages check-messages clean up down restart deploy setup-streams

help:
	@echo "Available commands:"
	@echo "  make up            - Start Arroyo bridge services"
	@echo "  make down          - Stop services"
	@echo "  make restart       - Restart services"
	@echo "  make setup-streams - Create required NATS streams"
	@echo "  make deploy        - Deploy the Arroyo pipeline"
	@echo "  make test          - Run complete test (start + deploy + send messages + check Kafka + stop)"
	@echo "  make send-messages - Send test messages to NATS"
	@echo "  make check-messages - Check if messages arrived in Kafka"
	@echo "  make clean         - Clean up test data"

test: up deploy send-messages check-messages down

send-messages:
	@echo '{"id": "test-001", "value": 42.5, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo '{"id": "test-002", "value": 73.8, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@echo '{"id": "test-003", "value": 19.2, "timestamp": '$$(date +%s)000', "test": true}' | nats pub sensor.readings --server localhost:14222
	@sleep 5

check-messages:
	@docker exec redpanda rpk topic consume sensor_readings_arroyo --num 3 || echo "No messages found"

clean:
	@docker exec redpanda rpk topic delete sensor_readings_arroyo || true

up:
	docker compose up -d
	@sleep 5

down:
	docker compose down -v

restart:
	docker compose down -v
	docker compose up -d
	@sleep 10

setup-streams:
	@nats stream add sensor-stream --subjects "sensor.*" --storage file --replicas 1 --retention limits --max-msgs-per-subject 1000 --max-age 24h --max-bytes 1GB --server localhost:14222 --defaults 2>/dev/null || true

deploy:
	@curl -s http://localhost:5115/health > /dev/null || (echo "Arroyo not ready" && exit 1)
	@docker logs arroyo-runner 2>/dev/null | grep -q "Pipeline running" || echo "Pipeline not yet running, check logs with: docker logs arroyo-runner"
