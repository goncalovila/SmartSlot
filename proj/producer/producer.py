import os
import time
import json
import logging
import pika
import random
import requests
import threading

from datetime import datetime
from zoneinfo import ZoneInfo

logging.basicConfig(level=logging.INFO)

RABBITMQ_HOST = os.getenv("RABBITMQ_HOST", "localhost")
RABBITMQ_PORT = int(os.getenv("RABBITMQ_PORT", 5672))
RABBITMQ_USER = os.getenv("RABBITMQ_USER", "admin")
RABBITMQ_PASS = os.getenv("RABBITMQ_PASS", "parkMadeSimple")
BACKEND_URL = os.getenv("BACKEND_URL", "http://localhost:8080")

OCCUPANCY_EXCHANGE_NAME = "occupancy.exchange"
OCCUPANCY_QUEUE_NAME = "occupancy.updates"
OCCUPANCY_ROUTING_KEY = "occupancy.updates"

CONFIG_EXCHANGE_NAME = "config.exchange"
CONFIG_QUEUE_NAME = "sensor.parking.config"
CONFIG_ROUTING_KEY = "structure.changed"

POLL_INTERVAL = 1
REFRESH_INTERVAL = 300

# Ajustar valores para mais/menos movimento.
ENTRY_PROBABILITY = 0.08
EXIT_PROBABILITY = 0.05

# lugares processados por ciclo.
SPOTS_PER_TICK = 5

spots = {}
spot_states = {}
spots_lock = threading.Lock()


def connect_rabbitmq():
    credentials = pika.PlainCredentials(RABBITMQ_USER, RABBITMQ_PASS)

    params = pika.ConnectionParameters(
        host=RABBITMQ_HOST,
        port=RABBITMQ_PORT,
        credentials=credentials,
        heartbeat=60
    )

    for _ in range(10):
        try:
            return pika.BlockingConnection(params)
        except Exception as e:
            logging.warning(f"RabbitMQ connection failed, retrying: {e}")
            time.sleep(3)

    raise RuntimeError("RabbitMQ connection failed.")


def parse_time(value):
    if len(value) == 5:
        return datetime.strptime(value, "%H:%M").time()

    return datetime.strptime(value, "%H:%M:%S").time()


def is_park_open_now(open_time, closure_time, now=None):
    now = now or datetime.now(ZoneInfo("Europe/Lisbon"))
    current_time = now.time()

    if open_time == closure_time:
        return True

    if closure_time > open_time:
        return open_time <= current_time < closure_time

    return current_time >= open_time or current_time < closure_time


def generate_license_plate():
    return f"{random.randint(10, 99)}-AB-{random.randint(10, 99)}"


def fetch_sensor_spots():
    while True:
        try:
            resp = requests.get(
                f"{BACKEND_URL}/parks/sensor/spots",
                timeout=5
            )

            resp.raise_for_status()

            data = resp.json()

            if data:
                logging.info(f"Loaded {len(data)} sensor spots from backend.")
                return data

            logging.info("Backend returned no spots yet, retrying...")

        except Exception as e:
            logging.warning(f"Could not fetch sensor spots: {e}")

        time.sleep(3)


def refresh_spots():
    global spots
    global spot_states

    sensor_spots = fetch_sensor_spots()

    new_spots = {}

    for item in sensor_spots:
        spot_id = item["spotId"]

        new_spots[spot_id] = {
            "spotId": spot_id,
            "parkId": item.get("parkId"),
            "openTime": parse_time(item["openTime"]),
            "closureTime": parse_time(item["closureTime"]),
        }

    with spots_lock:
        old_states = spot_states

        spots = new_spots

        # Mantém o estado dos lugares que continuam a existir.
        # Cria estado inicial para lugares novos.
        spot_states = {}

        for item in sensor_spots:
            spot_id = item["spotId"]

            if spot_id in old_states:
                spot_states[spot_id] = old_states[spot_id]
            else:
                occupied = item.get("occupied", False)

                spot_states[spot_id] = {
                    "occupied": occupied,
                    "licensePlate": item.get("licensePlate") if occupied else None
                }

        # Lugares removidos desaparecem automaticamente porque não entram no novo dicionário.

    logging.info(f"Spots refreshed. Total: {len(new_spots)}")


def get_spots_snapshot():
    with spots_lock:
        return dict(spots), dict(spot_states)


def update_spot_state(spot_id, occupied, license_plate):
    with spots_lock:
        if spot_id not in spot_states:
            return

        spot_states[spot_id] = {
            "occupied": occupied,
            "licensePlate": license_plate
        }


def publish_occupancy_event(channel, spot_id, occupied, license_plate):
    payload = {
        "spotId": spot_id,
        "occupied": occupied,
        "licensePlate": license_plate
    }

    channel.basic_publish(
        exchange=OCCUPANCY_EXCHANGE_NAME,
        routing_key=OCCUPANCY_ROUTING_KEY,
        body=json.dumps(payload),
        properties=pika.BasicProperties(delivery_mode=2)
    )

    logging.info(f"Emitted: {payload}")


def simulate_one_tick(channel):
    spots_snapshot, states_snapshot = get_spots_snapshot()

    if not spots_snapshot:
        logging.warning("No spots available. Waiting...")
        return

    spot_ids = list(spots_snapshot.keys())
    random.shuffle(spot_ids)

    selected_spots = spot_ids[:min(SPOTS_PER_TICK, len(spot_ids))]

    for spot_id in selected_spots:
        spot = spots_snapshot[spot_id]
        state = states_snapshot.get(spot_id)

        if state is None:
            continue

        open_time = spot["openTime"]
        closure_time = spot["closureTime"]

        park_open = is_park_open_now(open_time, closure_time)

        occupied = state["occupied"]

        # Parque fechado: todos os carros que ainda estão ocupados têm de sair.
        if not park_open:
            if occupied:
                publish_occupancy_event(
                    channel=channel,
                    spot_id=spot_id,
                    occupied=False,
                    license_plate=None
                )

                update_spot_state(
                    spot_id=spot_id,
                    occupied=False,
                    license_plate=None
                )

            continue

        # Parque aberto e lugar livre: pode entrar um carro.
        if not occupied:
            if random.random() < ENTRY_PROBABILITY:
                license_plate = generate_license_plate()

                publish_occupancy_event(
                    channel=channel,
                    spot_id=spot_id,
                    occupied=True,
                    license_plate=license_plate
                )

                update_spot_state(
                    spot_id=spot_id,
                    occupied=True,
                    license_plate=license_plate
                )

            continue

        # Parque aberto e lugar ocupado: pode sair.
        if random.random() < EXIT_PROBABILITY:
            publish_occupancy_event(
                channel=channel,
                spot_id=spot_id,
                occupied=False,
                license_plate=None
            )

            update_spot_state(
                spot_id=spot_id,
                occupied=False,
                license_plate=None
            )


def start_config_event_consumer():
    connection = connect_rabbitmq()
    channel = connection.channel()

    channel.exchange_declare(
        exchange=CONFIG_EXCHANGE_NAME,
        exchange_type="topic",
        durable=True
    )

    channel.queue_declare(
        queue=CONFIG_QUEUE_NAME,
        durable=True
    )

    channel.queue_bind(
        exchange=CONFIG_EXCHANGE_NAME,
        queue=CONFIG_QUEUE_NAME,
        routing_key=CONFIG_ROUTING_KEY
    )

    def callback(ch, method, properties, body):
        try:
            event = json.loads(body)

            logging.info(f"Received config event: {event}")

            event_type = event.get("type")

            if event_type == "PARKING_STRUCTURE_CHANGED":
                refresh_spots()

            ch.basic_ack(delivery_tag=method.delivery_tag)

        except Exception as e:
            logging.exception(f"Failed to process config event: {e}")
            ch.basic_nack(delivery_tag=method.delivery_tag, requeue=True)

    channel.basic_qos(prefetch_count=1)

    channel.basic_consume(
        queue=CONFIG_QUEUE_NAME,
        on_message_callback=callback
    )

    logging.info("Listening for parking structure changes...")

    channel.start_consuming()


def main():
    refresh_spots()

    config_thread = threading.Thread(
        target=start_config_event_consumer,
        daemon=True
    )

    config_thread.start()

    connection = connect_rabbitmq()
    channel = connection.channel()

    channel.exchange_declare(
        exchange=OCCUPANCY_EXCHANGE_NAME,
        exchange_type="topic",
        durable=True
    )

    channel.queue_declare(
        queue=OCCUPANCY_QUEUE_NAME,
        durable=True
    )

    channel.queue_bind(
        exchange=OCCUPANCY_EXCHANGE_NAME,
        queue=OCCUPANCY_QUEUE_NAME,
        routing_key=OCCUPANCY_ROUTING_KEY
    )

    last_refresh = time.monotonic()

    while True:
        if time.monotonic() - last_refresh >= REFRESH_INTERVAL:
            refresh_spots()
            last_refresh = time.monotonic()

        simulate_one_tick(channel)

        time.sleep(POLL_INTERVAL)


if __name__ == "__main__":
    main()