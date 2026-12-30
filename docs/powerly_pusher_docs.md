# Pusher WebSocket Events Documentation

## Overview
This document describes the [Pusher](https://pusher.com/docs/channels/) WebSocket events that carry real-time updates about charging orders in the Powerly platform.

---

## Table of Contents
- [Connection Setup](#connection-setup)  
- [Authentication](#authentication)  
- [Channel Subscription](#channel-subscription)  
- [Events](#events)  
- [In the App](#in-the-app)

---

## Connection Setup

### Configuration

| Parameter       | Value                                                             |
|-----------------|-------------------------------------------------------------------|
| Host            | `api.powerly.app`                                            |
| App Key         | `8735473`                                                     |
| WSS Port        | `443`                                                             |
| Auth Endpoint   | `https://api.powerly.app/broadcasting/auth`                 |

---

## Authentication

All private channels require authorization.

Include your bearer token in the header:

```
Authorization: Bearer {USER_TOKEN}
```

---

## Channel Subscription

Subscribe to private order channels:

```
private-orders.{ORDER_ID}
```

Example:

```
private-orders.2149
```

---

## Events

### 1. ChargePointConsumption

**Event:** `App\Events\ChargePointConsumption`  
**Trigger:** Fired periodically during an active charging session to report consumption updates.

#### Payload

```json
{
  "channel": "private-orders.2149",
  "event": "App\\Events\\ChargePointConsumption",
  "data": {
    "order": {
      "id": 2149,
      ...
    }
  }
}
```

*(The payload is shortened.)*

---

### 2. ChargePointOrderCompleted

**Event:** `App\Events\ChargePointOrderCompleted`  
**Trigger:** Fired when a charging session is completed or stopped.

#### Payload

```json
{
  "channel": "private-orders.2149",
  "event": "App\\Events\\ChargePointOrderCompleted",
  "data": {
    "chargePoint": {
      "id": 626,
      ...
    }
  }
}
```

---

## In the App

The app connects with its own Pusher client, which works on Android, iOS and web:

| Class | Module | Does |
|---|---|---|
| `PusherManager` | `core:domain` | The interface the ViewModels use |
| `PusherManagerImpl` | `core:managers` | Subscribes to the events above, and turns them into sessions |
| `PusherClient` | `core:managers` | Connects, signs the private channels, and reconnects when the connection drops |

The host and the app key are `PUSHER_HOST` and `PUSHER_APP_KEY` of the secrets files.

```kotlin
pusherManager.initPusherManager()
pusherManager.connect()

pusherManager.subscribeConsumption(sessionId) { session ->
    // the session with its latest consumption
}
pusherManager.subscribeSessionCompletion(sessionId)
pusherManager.sessionCompletionFlow.collect { session ->
    // not null once the charging completes
}
```

`disconnect()` leaves all channels and closes the connection.
