# Bulk Message Sender

A Spring Boot prototype for composing message templates, previewing them against MySQL records and publishing the resulting messages to Kafka. The consumer logs each message. SMS delivery is unimplemented.

## Local setup

Use JDK 17 or 21, Maven 3.9, MySQL and Kafka. Compile with `mvn compile`. The application needs an existing database and a reachable Kafka broker to run.

| Environment variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC URL for a disposable MySQL database |
| `DB_USERNAME` | Local database account |
| `DB_PASSWORD` | Password supplied outside the repository |
| `KAFKA_BOOTSTRAP_SERVERS` | Broker address, defaults to `localhost:9092` |

Table discovery currently expects a schema named `public`. Employee queries refer to `employee` and `t_proccess_salary`. See `DatabaseService.java` for the expected fields. The repository contains no schema migrations or employee data.

Once configured, run `mvn spring-boot:run` and open http://localhost:8080. The application declares a topic named `bulk-messages` with ten partitions and one replica.

## Preview routes

- `POST /api/employees/preview` accepts employee IDs and a message template.
- `POST /api/preview` accepts table selections and a message template.
- `POST /api/send` publishes messages to Kafka.

## Scope

Use synthetic data on an isolated development machine. The prototype constructs queries from user selections, logs message text and has no access controls. Keep it off public networks. The two preview flows still share UI controls and need integration testing.
