# SmartSlot : Parking Made Simple
#### IES 25/56 - Universidade de Aveiro

---

## Setup Guide

### Prerequisites

- [Docker](https://www.docker.com/get-started) and Docker Compose

---

### Running with Docker

```bash
$ cd proj
$ docker compose up --build
```


| Access              | URL                                           |
|---------------------|-----------------------------------------------|
| SmartSlot App       | http://localhost                              |
| API Documentation   | http://localhost:8080/swagger-ui/index.html#/ |
| RabbitMQ Management | http://localhost:15672                        |

> Default credentials for RabbitMQ and Database: **user** `admin` / **password** `parkMadeSimple`

To stop and remove containers:

```bash
$ docker compose down
```

To also delete the database volume:

```bash
$ docker compose down -v
```

---

### Testing the Progressive Web App (PWA)

SmartSlot is installable as a PWA on both desktop and mobile.

**Desktop**

> I recommend using Chrome since Firefox doesn't seem to support PWA

1. Open `http://localhost`
2. Click the installation icon in the address bar (or go to **⋮ Menu → Install SmartSlot**)
3. The app opens in a standalone window, independent of the browser

**Mobile**

Mobile devices need your machine's local IP address (e.g. `192.168.x.x`). Find it with:

```bash
# Windows
ipconfig | findstr IPv4

# macOS
ipconfig getifaddr en0

# Linux
hostname -I
```

1. Ensure your phone is on the same Wi-Fi network as your machine
2. Open `http://<your-local-ip>` in your browser
3. Android: tap **⋮ Menu → Add to Home screen**
4. iOS: tap the **Share** button → **Add to Home Screen**

---

## Project Team

| Role           | Name               | Number                       |
|----------------|--------------------|------------------------------|
| Team Manager   | Gonçalo Figueiredo | 125990                       |
| Product Owner  | João Ribeiro       | 119625                       |
| Architect      | Bernardo Santos    | 125962                       |
| DevOps master  | Cristiane Moreno   | 128076                       |