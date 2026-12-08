# Alert event contract

The Flink processor will write one alert event to the Kafka `alerts` topic for
each transaction it flags. The API service reads these events and stores them.
The Flink writer is not built yet. This folder is the shared definition of that
message, so both sides can be tested against the same files.

| File | Purpose |
| --- | --- |
| `alert-event.schema.json` | JSON Schema (draft 2020-12) for one alert event |
| `alert-event.v1.json` | A valid version 1 event |
| `alert-event.future-version.json` | A version 2 event with an extra field, used to check that readers ignore fields they do not know |

## Topic

| Setting | Value |
| --- | --- |
| Name | `alerts` |
| Partitions | 3 |
| Retention | 7 days |
| Message key | `cardId` |
| Message value | One alert event as UTF-8 JSON |

The topic is created by the `kafka-init` service in
`infrastructure/docker-compose.yml`. Automatic topic creation is turned off.

Kafka keeps messages in order only within a partition. Using `cardId` as the key
sends every alert for one card to the same partition, so a reader sees a card's
alerts in the order they were written.

## Fields

All fields are required.

| Field | Type | Rules | Meaning |
| --- | --- | --- | --- |
| `schemaVersion` | integer | at least 1 | Version of this contract the writer used |
| `eventId` | string | UUID (Universally Unique Identifier) | Unique ID of this alert event |
| `transactionReference` | string | 1 to 255 characters | ID of the transaction that raised the alert |
| `cardId` | string | 1 to 64 characters | Card the transaction belongs to |
| `riskScore` | number | 0 to 1 | How likely the detector thinks fraud is |
| `ruleId` | string | `^[A-Z][A-Z0-9_]{0,63}$`, for example `HIGH_AMOUNT` | Detection rule that fired |
| `eventTime` | string | RFC 3339 (Request for Comments 3339) date-time; writers use UTC (Coordinated Universal Time), for example `2026-11-27T10:15:30.123Z` | When the alert was raised |

### Duplicates

Kafka can deliver the same message more than once, for example when a reader
crashes before it records its progress. The API service uses `eventId` as the
alert's primary key, so a message it has already stored is skipped.

### Invalid messages

The API service sends a message it cannot read (not JSON, a missing field, or a
value that breaks the rules above) to the `alerts.DLT` topic without retrying it,
and moves on to the next message. Kafka adds headers that name the original
topic, partition, offset and the error.

### Time format

`eventTime` is an RFC 3339 date-time string. Messages on the `transactions`
topic currently use a different format: their `timestamp` field is a number of milliseconds since
1970-01-01 UTC. Readers of both topics need to handle each format separately.

## Versioning

Changes to this contract are additive only:

* A new version may add optional fields.
* A new version must not remove a field, rename it, or change its type or rules.
* Readers must ignore fields they do not know.
* A writer sets `schemaVersion` to the version it follows.

A change that breaks these rules needs a new topic.

## Tests

Both services read the files in this folder in their tests:

* `backend/api_service`: `AlertEventContractTest` checks that both samples match
  the schema, that the schema rejects invalid and missing fields, and that both
  samples deserialize into the service's `AlertEvent` class.
* `backend/flink_processor`: `AlertEventContractTest` checks that an `AlertEvent`
  serialized by the processor matches the schema and the version 1 sample, and
  that both samples deserialize.

Continuous integration runs both modules when a file in this folder changes.
