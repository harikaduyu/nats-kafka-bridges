#!/usr/bin/env python3
"""
Simple NATS to Kafka Bridge (without JetStream)
"""

import asyncio
import json
import logging
import os
import time
from typing import Dict, Any

import nats
from kafka import KafkaProducer
from kafka.errors import KafkaError

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

class SimpleNATSToKafkaBridge:
    def __init__(self):
        self.nats_url = os.getenv('NATS_URL', 'nats://localhost:4222')
        self.kafka_brokers = os.getenv('KAFKA_BROKERS', 'localhost:9092')
        self.nats_subject = os.getenv('NATS_SUBJECT', 'sensor.readings')
        self.kafka_topic = os.getenv('KAFKA_TOPIC', 'sensor_readings_python')
        
        self.nc = None
        self.producer = None
        
    async def connect_nats(self):
        """Connect to NATS server"""
        try:
            self.nc = await nats.connect(self.nats_url)
            logger.info(f"Connected to NATS at {self.nats_url}")
        except Exception as e:
            logger.error(f"Failed to connect to NATS: {e}")
            raise
            
    def connect_kafka(self):
        """Connect to Kafka cluster with retry"""
        max_retries = 10
        retry_delay = 2
        
        for attempt in range(max_retries):
            try:
                self.producer = KafkaProducer(
                    bootstrap_servers=self.kafka_brokers.split(','),
                    value_serializer=lambda v: json.dumps(v).encode('utf-8'),
                    key_serializer=lambda k: k.encode('utf-8') if k else None,
                    acks='all',
                    retries=3
                )
                logger.info(f"Connected to Kafka at {self.kafka_brokers}")
                return
            except Exception as e:
                logger.warning(f"Failed to connect to Kafka (attempt {attempt + 1}/{max_retries}): {e}")
                if attempt < max_retries - 1:
                    logger.info(f"Retrying in {retry_delay} seconds...")
                    time.sleep(retry_delay)
                else:
                    logger.error(f"Failed to connect to Kafka after {max_retries} attempts")
                    raise
            
    async def message_handler(self, msg):
        """Handle incoming NATS messages"""
        try:
            # Decode message
            data = msg.data.decode('utf-8')
            logger.info(f"Received message: {data}")
            
            # Parse JSON
            try:
                json_data = json.loads(data)
            except json.JSONDecodeError:
                logger.error(f"Invalid JSON: {data}")
                return
                
            # Add timestamp if not present
            if 'timestamp' not in json_data:
                json_data['timestamp'] = int(time.time() * 1000)
                
            # Send to Kafka
            future = self.producer.send(
                self.kafka_topic,
                value=json_data,
                key=json_data.get('id', 'unknown')
            )
            
            # Wait for send to complete
            record_metadata = future.get(timeout=10)
            logger.info(f"Message sent to Kafka topic {record_metadata.topic} partition {record_metadata.partition} offset {record_metadata.offset}")
            
        except KafkaError as e:
            logger.error(f"Kafka error: {e}")
        except Exception as e:
            logger.error(f"Error processing message: {e}")
            
    async def subscribe_to_nats(self):
        """Subscribe to NATS subject"""
        try:
            # Subscribe to NATS subject
            await self.nc.subscribe(self.nats_subject, cb=self.message_handler)
            logger.info(f"Subscribed to {self.nats_subject}")
            
            # Keep the connection alive
            while True:
                await asyncio.sleep(1)
                    
        except Exception as e:
            logger.error(f"Failed to subscribe to NATS: {e}")
            raise
            
    async def run(self):
        """Main run method"""
        try:
            # Connect to services
            await self.connect_nats()
            self.connect_kafka()
            
            # Start consuming
            await self.subscribe_to_nats()
            
        except KeyboardInterrupt:
            logger.info("Shutting down...")
        except Exception as e:
            logger.error(f"Unexpected error: {e}")
        finally:
            if self.nc:
                await self.nc.close()
            if self.producer:
                self.producer.close()

async def main():
    bridge = SimpleNATSToKafkaBridge()
    await bridge.run()

if __name__ == "__main__":
    asyncio.run(main())
