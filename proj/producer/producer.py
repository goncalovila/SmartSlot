import os, time, json, logging, pika, random, requests

logging.basicConfig(level=logging.INFO)

RABBITMQ_HOST    = os.getenv("RABBITMQ_HOST", "localhost")
RABBITMQ_PORT    = int(os.getenv("RABBITMQ_PORT", 5672))
RABBITMQ_USER    = os.getenv("RABBITMQ_USER", "admin")
RABBITMQ_PASS    = os.getenv("RABBITMQ_PASS", "parkMadeSimple")
BACKEND_URL      = os.getenv("BACKEND_URL", "http://localhost:8080")
QUEUE_NAME       = "occupancy.updates"
POLL_INTERVAL    = 1
REFRESH_INTERVAL = 300  # re-fetch spot IDs every 5 minutes


def connect_rabbitmq():
    credentials = pika.PlainCredentials(RABBITMQ_USER, RABBITMQ_PASS)
    params = pika.ConnectionParameters(
        host=RABBITMQ_HOST, port=RABBITMQ_PORT,
        credentials=credentials, heartbeat=60
    )
    for _ in range(10):
        try:
            return pika.BlockingConnection(params)
        except Exception:
            time.sleep(3)
    raise RuntimeError("RabbitMQ connection failed.")


def fetch_spot_ids():
    attempt = 0
    while True:
        try:
            resp = requests.get(f"{BACKEND_URL}/parks/sensor/spot-ids", timeout=5)
            ids = resp.json()
            if ids:
                logging.info(f"Loaded {len(ids)} spot IDs from backend.")
                return ids
            logging.info("Backend returned no spot IDs yet (DB may still be seeding), retrying...")
        except Exception as e:
            logging.warning(f"Could not fetch spot IDs: {e}")
        attempt += 1
        time.sleep(3)


def main():
    connection = connect_rabbitmq()
    channel = connection.channel()
    channel.queue_declare(queue=QUEUE_NAME, durable=True)

    spot_ids = fetch_spot_ids()
    last_refresh = time.monotonic()

    while True:
        if time.monotonic() - last_refresh >= REFRESH_INTERVAL:
            spot_ids = fetch_spot_ids()
            last_refresh = time.monotonic()

        spot_id = random.choice(spot_ids)
        occupied = random.choice([True, False])
        license_plate = f"{random.randint(10,99)}-AB-{random.randint(10,99)}" if occupied else None

        payload = {"spotId": spot_id, "occupied": occupied, "licensePlate": license_plate}

        channel.basic_publish(
            exchange="",
            routing_key=QUEUE_NAME,
            body=json.dumps(payload),
            properties=pika.BasicProperties(delivery_mode=2)
        )

        logging.info(f"Emitted: {payload}")
        time.sleep(POLL_INTERVAL)


if __name__ == "__main__":
    main()
