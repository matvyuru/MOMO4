# Библиотека — JMS, журналирование и уведомления

Практическая работа №4. Добавление механизма журналирования изменений и системы email-уведомлений в REST-приложение на Spring Boot с использованием JMS (ActiveMQ Artemis).

## Технологии

- **Spring Boot 3.3.5**
- **Spring Web** — REST API
- **Spring Data JPA + Hibernate 6** — слой данных
- **PostgreSQL** — СУБД
- **Spring JMS + ActiveMQ Artemis (embedded)** — обмен сообщениями
- **Spring Mail + Yandex SMTP** — email-уведомления

## Архитектура

| Компонент | Назначение |
|---|---|
| `LibraryRestController` | REST API (CRUD для авторов и книг) |
| `LibraryService` | Бизнес-логика, отправка JMS-событий при изменениях |
| `AuditMessageSender` | Отправка `AuditEvent` в очереди `audit.queue` и `notification.queue` |
| `AuditListener` (`@JmsListener`) | MDP: записывает события в таблицу `audit_log` |
| `NotificationListener` (`@JmsListener`) | MDP: отправляет email при `Book` + `INSERT`/`DELETE` |
| `AuditLog` | JPA-сущность таблицы `audit_log` |

## База данных

Основные таблицы: `authors`, `books`, `audit_log`.

`audit_log`:

| Поле | Описание |
|---|---|
| `id` | Первичный ключ |
| `entity_type` | `Author` или `Book` |
| `entity_id` | ID изменённой сущности |
| `action` | `INSERT`, `UPDATE`, `DELETE` |
| `details` | Описание изменения |
| `created_at` | Время события |

SQL-скрипт: `src/main/resources/schema.sql`.

## JMS

- Брокер: **ActiveMQ Artemis** в режиме `embedded`.
- Очереди: `audit.queue` (журнал), `notification.queue` (email).
- Сообщение: `AuditEvent` (`entityType`, `entityId`, `action`, `details`).
- Отправка: `AuditMessageSender.send(...)` после каждого `save`/`delete` в `LibraryService`.

## Условие email-уведомлений

Уведомления отправляются только при:

- `entityType = "Book"` **и**
- `action = "INSERT"` или `"DELETE"`.

Изменения авторов и `UPDATE` книг в журнал пишутся, но письма не отправляются.

## Настройка

`src/main/resources/application.properties`:

```properties
# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/library_db
spring.datasource.username=postgres
spring.datasource.password=123456

# Artemis (embedded)
spring.artemis.mode=embedded
spring.artemis.embedded.enabled=true
spring.artemis.embedded.persistent=false
spring.artemis.embedded.queues=audit.queue,notification.queue

# Yandex SMTP
spring.mail.host=smtp.yandex.ru
spring.mail.port=465
spring.mail.username=ваш_адрес@yandex.ru
spring.mail.password=пароль_приложения
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.ssl.enable=true
spring.mail.properties.mail.smtp.starttls.enable=false
spring.mail.properties.mail.smtp.ssl.trust=smtp.yandex.ru

server.port=8084
