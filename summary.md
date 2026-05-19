# Báo cáo Phân tích Thiết kế Hệ thống — Event Ticketing System

## Mục lục

1. [Tổng quan dự án](#1-tổng-quan-dự-án)
2. [Kiến trúc thiết kế](#2-kiến-trúc-thiết-kế)
   - 2.1. Mô hình kiến trúc tổng thể
   - 2.2. Sơ đồ luồng dữ liệu và thành phần
   - 2.3. Hệ thống Message Broker (Apache Kafka)
   - 2.4. Cơ chế Service Discovery (Eureka)
   - 2.5. Hạ tầng Docker
3. [Thiết kế cơ sở dữ liệu](#3-thiết-kế-cơ-sở-dữ-liệu)
   - 3.1. Hệ quản trị CSDL
   - 3.2. Sơ đồ thực thể - quan hệ (ERD)
   - 3.3. Chi tiết từng bảng
   - 3.4. Cơ chế tối ưu và bảo vệ dữ liệu
4. [Phát triển Backend](#4-phát-triển-backend)
   - 4.1. Công nghệ và Framework
   - 4.2. User Service
   - 4.3. Event Catalog Service
   - 4.4. Booking Service
   - 4.5. Recommendation Service
   - 4.6. Notification Service
   - 4.7. Gateway Service
   - 4.8. Eureka Service
   - 4.9. Shared Libraries
5. [Phát triển Frontend](#5-phát-triển-frontend)
   - 5.1. Công nghệ và Thư viện
   - 5.2. Cấu trúc thư mục
   - 5.3. Module Khám phá sự kiện (Discovery)
   - 5.4. Module Đặt vé và Quản lý đơn hàng
   - 5.5. Module Admin Dashboard
   - 5.6. Module Organizer Dashboard
   - 5.7. Module Xác thực và Hồ sơ
   - 5.8. Đa ngôn ngữ (i18n)
   - 5.9. Cơ chế phân quyền Client-side

---

## 1. Tổng quan dự án

**Event Ticketing System** là hệ thống đặt vé sự kiện trực tuyến xây dựng theo kiến trúc **Microservices** với Spring Boot và Spring Cloud. Hệ thống hỗ trợ xác thực JWT, phân quyền theo ba vai trò (USER, ORGANIZER, ADMIN), đặt vé theo thời gian thực với cơ chế chống bán vượt quá số lượng (Overselling Prevention) đa tầng, và hệ thống gợi ý sự kiện dựa trên Collaborative Filtering.

**Mục tiêu:** Cung cấp nền tảng cho phép người dùng khám phá và đặt vé sự kiện; nhà tổ chức (ORGANIZER) quản lý sự kiện, xem danh sách người đặt vé, xuất báo cáo Excel và theo dõi thống kê; quản trị viên (ADMIN) giám sát toàn bộ hệ thống.

**Phạm vi:** 6 microservices, 1 API Gateway, 1 Service Discovery, SPA frontend (React).

---

## 2. Kiến trúc thiết kế

### 2.1. Mô hình kiến trúc tổng thể — Microservices

Hệ thống áp dụng kiến trúc **Microservices** với các lý do thiết kế:

| Yếu tố | Lý do lựa chọn |
|---|---|
| **Tính độc lập nghiệp vụ** | Mỗi service phụ trách một domain riêng biệt (User, Event, Booking, Recommendation, Notification) với ranh giới rõ ràng |
| **Khả năng mở rộng** | Booking service cần scale để xử lý lượng đặt vé đồng thời cao; các service khác không bị ảnh hưởng |
| **Cô lập lỗi** | Recommendation service gặp sự cố không làm gián đoạn luồng đặt vé hoặc đăng nhập |
| **Công nghệ đa dạng** | Các service có thể dùng phiên bản Spring Boot khác nhau (3.2.5 cho services chính, 4.0.5 cho vuhso-data library) |
| **Triển khai độc lập** | Mỗi service có Maven wrapper riêng, có thể build và deploy không phụ thuộc lẫn nhau |

Các service giao tiếp qua hai kênh:
- **Đồng bộ (REST)**: Client → Gateway → Backend services (HTTP qua Spring Cloud Gateway); nội bộ giữa các service qua RestTemplate
- **Bất đồng bộ (Message)**: Qua Apache Kafka (booking events, new events, notification requests)

### 2.2. Sơ đồ luồng dữ liệu và thành phần

```
┌──────────┐                    ┌────────────────────────────────────────────────────┐
│  Client  │                    │               Docker Compose                        │
│ React 19 │                    │                                                    │
│ (3000)   │                    │  ┌───────────┐   ┌───────────┐   ┌───────────┐   │
│          │                    │  │ PostgreSQL │   │   Redis   │   │   Kafka   │   │
│          │                    │  │   (5432)  │   │  (6379)   │   │(9092/9093)│   │
└────┬─────┘                    │  └─────┬─────┘   └─────┬─────┘   └─────┬─────┘   │
     │                           │        │               │               │         │
     │  HTTP (Vite Proxy)        │        │               │               │         │
     │  /user/v1/*               │  ┌─────┴───────────────┴───────────────┴─────┐   │
     │  /event/v1/*              │  │             Microservices                  │   │
     │  /booking/v1/*            │  │  ┌──────────┐ ┌──────────┐ ┌──────────┐  │   │
     ▼                           │  │  │   User   │ │  Event   │ │ Booking  │  │   │
┌───────────┐                    │  │  │  (8081)  │ │ Catalog  │ │ (8083)   │  │   │
│  Gateway  │───────────────────────>│  │          │ │ (8082)   │ │          │  │   │
│  (8888)   │   Route Dispatch   │  │  └──────────┘ └──────────┘ └──────────┘  │   │
│           │   + JWT Auth       │  │  ┌──────────┐ ┌──────────────┐            │   │
│           │                    │  │  │ Recomme- │ │ Notification │            │   │
│           │                    │  │  │ ndation  │ │   (8085)     │            │   │
└─────┬─────┘                    │  │  │ (8084)   │ │              │            │   │
      │                          │  │  └──────────┘ └──────────────┘            │   │
      │                          │  └────────────────────────────────────────────┘   │
      │                          │                                                    │
      │  Service Registration    │  ┌───────────┐   ┌──────────┐   ┌───────────┐   │
      └──────────────────────────>  │  Eureka   │   │ Kafka-UI │   │ Zookeeper │   │
                                    │  (8761)   │   │  (8080)  │   │  (2181)   │   │
                                    └───────────┘   └──────────┘   └───────────┘   │
                                                                                    │
                                                                                    └───
```

**Luồng request chi tiết:**

1. Client gửi HTTP request đến Vite dev server (port 3000)
2. Vite proxy chuyển tiếp đến Gateway (port 8888) dựa trên path prefix (`/user/v1`, `/event/v1`, `/booking/v1`)
3. Gateway kiểm tra JWT token trong `Authorization` header qua `JwtAuthenticationFilter` (GlobalFilter)
4. Nếu token hợp lệ, Gateway giải mã và inject các header: `X-User-Id`, `X-Username`, `X-Role` vào request
5. Gateway route request đến backend service tương ứng dựa trên path prefix (định nghĩa trong `RouteConfig.java`)
6. Backend service nhận request đã được xác thực, xử lý nghiệp vụ và trả về response

**Bảng route mapping của Gateway:**

| Route ID | Path Pattern | Backend | Port |
|---|---|---|---|
| `user_auth` | `/user/v1/auth/**` | user_service | 8081 |
| `user_service` | `/user/v1/users/**`, `/user/v1/admin/**` | user_service | 8081 |
| `user_files` | `/user/v1/files/**` | user_service | 8081 |
| `event_service` | `/event/v1/events/**`, `/event/v1/admin/**` | event_catalog_service | 8082 |
| `event_files` | `/event/v1/files/**` | event_catalog_service | 8082 |
| `booking_service` | `/booking/v1/bookings/**`, `/booking/v1/payments/**`, `/booking/v1/admin/**`, `/booking/v1/organizer/**` | booking_service | 8083 |

> **Lưu ý quan trọng:** Route được định nghĩa bằng Java code trong `RouteConfig.java`, không phải trong `application.yaml`. Thuộc tính `spring.cloud.gateway.discovery.locator.enabled` được set `false` — Gateway không tự động khám phá route từ Eureka.

**Public paths (không cần xác thực):**

| Path | Lý do |
|---|---|
| `/user/v1/auth/register` | Đăng ký tài khoản mới |
| `/user/v1/auth/login` | Đăng nhập |
| `/user/v1/auth/refresh` | Làm mới access token |
| `/user/v1/auth/verify-email` | Xác thực email bằng OTP |
| `/user/v1/files` | Truy cập ảnh tĩnh (avatar, ảnh sự kiện) |
| `/event/v1/files` | Truy cập ảnh tĩnh (ảnh sự kiện) |
| `/api-docs` | Swagger API documentation |
| `/swagger-ui` | Swagger UI |
| `/actuator` | Health check endpoints |

### 2.3. Hệ thống Message Broker — Apache Kafka

Kafka đóng vai trò trung tâm trong kiến trúc bất đồng bộ của hệ thống, cho phép các service giao tiếp mà không cần biết về nhau (loose coupling).

#### Cấu hình Kafka

| Thuộc tính | Giá trị | Giải thích |
|---|---|---|
| Zookeeper | port 2181 | Quản lý cluster metadata |
| Kafka internal | port 9092 | Giao tiếp nội bộ giữa các container |
| Kafka external | port 9093 | Giao tiếp từ localhost (development) |
| Partitions | 3 | Số partition mặc định cho mỗi topic |
| Replication Factor | 1 | Môi trường dev (production cần tối thiểu 3) |
| Auto-create Topics | enabled | Tự động tạo topic khi producer gửi message đầu tiên |
| Message Max Bytes | 10 MB | Giới hạn kích thước message |
| Retention | 168 giờ (7 ngày) | Thời gian lưu message |

#### Các Topic và luồng dữ liệu

```
┌──────────────────┐                         ┌──────────────────┐
│  booking_service │                         │ event_catalog_   │
│                  │                         │     service      │
│  BookingProducer │                         │                  │
│  BookingConsumer │                         │  EventService    │
│  BookingEventProd│                         │  .createEvent()  │
│                  │                         │                  │
└───┬──────┬───────┘                         └────────┬─────────┘
    │      │                                          │
    │      │  booking-requests                        │  new-events
    │      │  (async đặt vé)                          │  (sự kiện mới)
    │      │                                          │
    ▼      ▼                                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                          Apache Kafka                            │
│                                                                  │
│  ┌─────────────────────┐  ┌─────────────────────┐               │
│  │ booking-requests    │  │ booking-events      │               │
│  │ booking-requests.DLQ│  │ (PAID/CANCELLED/    │               │
│  │ booking-statuses    │  │  EXPIRED events)    │               │
│  └─────────┬───────────┘  └─────────┬───────────┘               │
│            │                        │                            │
│  ┌─────────────────────┐  ┌─────────────────────┐               │
│  │ new-events          │  │ notification-      │               │
│  │ (event được tạo)    │  │ requests           │               │
│  └─────────────────────┘  └─────────────────────┘               │
│                                                                  │
└────────────────────────────┬─────────────────────────────────────┘
                             │
        ┌────────────────────┼────────────────────┐
        │                    │                    │
        ▼                    ▼                    ▼
┌───────────────┐   ┌───────────────┐   ┌───────────────┐
│ booking_serv  │   │ recommenda-   │   │ notification  │
│ BookingCons-  │   │ tion_service  │   │ _service      │
│ umer (retry)  │   │               │   │               │
│               │   │ Recommendat-  │   │ Notificat-    │
│               │   │ ionConsumer   │   │ ionConsumer   │
│               │   │               │   │               │
│               │   │ Notification  │   │ MailService   │
│               │   │ TriggerSvc    │   │               │
└───────────────┘   └───────────────┘   └───────────────┘
```

#### Chi tiết từng Topic

**1. `booking-requests`**

| Thuộc tính | Chi tiết |
|---|---|
| **Producer** | `BookingProducer` (booking_service) |
| **Consumer** | `BookingConsumer` (booking_service — self-consuming pattern) |
| **Mục đích** | Xử lý đặt vé bất đồng bộ: nhận request từ controller, xử lý inventory với distributed lock, persist booking |
| **Partition Key** | `ticketTierId` — đảm bảo các request cho cùng loại vé được xử lý tuần tự trong cùng partition |
| **Cơ chế Retry** | `@RetryableTopic` với 4 lần thử, exponential backoff (1s → 2s → 4s → 8s) |
| **DLQ** | `booking-requests.DLQ` — message thất bại sau 4 lần retry được chuyển vào đây |
| **Exclusions** | Không retry với `DataIntegrityViolationException`, `InsufficientTicketsException`, `IllegalArgumentException` |
| **Idempotency** | Kiểm tra `IdempotencyService.recordInDb()` trước khi xử lý — tránh xử lý trùng lặp |

**2. `booking-events`**

| Thuộc tính | Chi tiết |
|---|---|
| **Producer** | `BookingEventProducer` (booking_service) |
| **Consumer** | `RecommendationConsumer` (recommendation_service), `NotificationConsumer` (notification_service) |
| **Mục đích** | Thông báo trạng thái booking thay đổi (PAID/CANCELLED/EXPIRED) |
| **Message DTO** | `BookingEventMessage` (trong vuhso-common): idempotencyKey, bookingId, userId, eventId, status, timestamp |
| **Xử lý tại Recommendation** | Lưu `UserEventInteraction` (userId, eventId, BOOKING, score=1.0) → Invalidate Redis cache cho user đó |
| **Xử lý tại Notification** | Gửi email xác nhận đặt vé / hủy vé cho người dùng |

**3. `new-events`**

| Thuộc tính | Chi tiết |
|---|---|
| **Producer** | `EventServiceImpl.createEvent()` (event_catalog_service) |
| **Consumer** | `RecommendationConsumer.onNewEvent()` (recommendation_service) |
| **Mục đích** | Thông báo sự kiện mới được tạo, trigger gợi ý cho người dùng phù hợp |
| **Message DTO** | `NewEventMessage` (trong vuhso-common): eventId, title, description, location, eventDate, category, timestamp |
| **Xử lý** | `NotificationTriggerService.triggerForNewEvent()` — tìm tất cả USER trong DB, gửi `NotificationMessage` qua Kafka topic `notification-requests` cho từng user (có dedup Redis 7 ngày) |

**4. `notification-requests`**

| Thuộc tính | Chi tiết |
|---|---|
| **Producer** | `NotificationTriggerService` (recommendation_service) |
| **Consumer** | notification_service |
| **Mục đích** | Yêu cầu gửi email thông báo sự kiện mới đến người dùng |
| **Dedup** | Redis key `notify:triggered:{userId}:{eventId}` với TTL 7 ngày |

### 2.4. Cơ chế Service Discovery (Eureka)

- **Eureka Server** chạy trên port 8761, được khởi động đầu tiên
- Tất cả các service đều có annotation `@EnableDiscoveryClient` và tự động đăng ký khi khởi động
- Mặc dù Gateway KHÔNG dùng Eureka để auto-routing (`discovery.locator.enabled=false`), các service vẫn đăng ký để theo dõi health và availability
- Health check endpoint: `/actuator/health`

### 2.5. Hạ tầng Docker

`docker compose up -d` khởi động đồng thời 7 container:

| Container | Image | Port | Phụ thuộc |
|---|---|---|---|
| `ets_database` | PostgreSQL 15 (custom Dockerfile) | 5432 | — |
| `ets_eureka` | Eureka (custom Dockerfile) | 8761 | — |
| `ets_zookeeper` | `confluentinc/cp-zookeeper:7.7.1` | 2181 | — |
| `ets_kafka` | `confluentinc/cp-kafka:7.7.1` | 9092, 9093 | zookeeper healthy |
| `ets_redis` | `redis:7-alpine` | 6379 | — |
| `ets_notification` | Custom Dockerfile | 8085 | DB + Kafka + Redis healthy |
| `ets_kafka_ui` | `provectuslabs/kafka-ui:latest` | 8080 | Kafka healthy |

Mỗi container đều có healthcheck riêng và kết nối qua internal network `ets_network` (bridge driver).

### 2.6. Giao tiếp liên service (Inter-Service Communication)

Ngoài giao tiếp qua Gateway, các service còn giao tiếp trực tiếp với nhau trong một số tình huống đặc thù:

| Từ | Đến | Phương thức | Mục đích |
|---|---|---|---|
| user_service (đăng ký) | notification_service | HTTP POST | Gửi email OTP xác thực |
| recommendation_service (startup) | notification_service | HTTP POST | Thông báo khởi động |
| booking_service (organizer) | user_service | HTTP POST batch | Lấy thông tin người dùng (username, email) cho danh sách người đặt vé |

Việc gọi trực tiếp được thực hiện qua `RestTemplate` với URL service được cấu hình trong `application.yaml`. Riêng `user_service` cung cấp endpoint nội bộ `/user/v1/internal/users/batch` (permitAll, không yêu cầu JWT) để các service khác truy vấn thông tin user theo batch.

---

## 3. Thiết kế cơ sở dữ liệu

### 3.1. Hệ quản trị CSDL

| Thành phần | Công nghệ | Phiên bản | Vai trò |
|---|---|---|---|
| **RDBMS chính** | PostgreSQL | 15+ | Lưu trữ toàn bộ dữ liệu nghiệp vụ (users, events, bookings, tickets, v.v.) |
| **Cache / Lock** | Redis | 7 (Alpine) | Cache recommendation, distributed lock (Redisson), idempotency keys (SETNX) |

**Mô hình CSDL**: Shared Database — tất cả các service dùng chung một PostgreSQL instance. Một số bảng được truy cập bởi nhiều service dưới dạng read-only projection.

**Kết nối**: `jdbc:postgresql://localhost:5432/ets` (user: `admin`, password: `admin123`)
**Connection Pool**: HikariCP (max pool = 10, min idle = 2 cho recommendation service)

### 3.2. Sơ đồ thực thể - quan hệ (ERD)

```
┌─────────────────────────────────────────────────────────────────────────────────────────┐
│                                     PostgreSQL (ets)                                      │
│                                                                                          │
│  ┌──────────────┐        ┌──────────────┐        ┌──────────────────┐                   │
│  │    users     │        │   events     │        │  ticket_tiers    │                   │
│  ├──────────────┤        ├──────────────┤        ├──────────────────┤                   │
│  │ id (PK)      │◄───────│ organizerId  │        │ id (PK)          │                   │
│  │ username     │        │ id (PK)      │──┐     │ eventId (FK)     │──┐                │
│  │ password     │        │ title        │  │     │ tierName         │  │                │
│  │ email        │        │ description  │  │     │ price            │  │                │
│  │ role (enum)  │        │ location     │  │     │ totalQuantity    │  │                │
│  │ isVerified   │        │ eventDate    │  │     │ availableQuantity│  │                │
│  │ otp          │        │ eventStatus  │  │     │ version (@Version)│  │                │
│  │ accessToken  │        │ publishStatus│  │     └──────────────────┘  │                │
│  │ fileId (FK)  │──┐     │ category     │  │                           │                │
│  └──────────────┘  │     │ currency     │  │                           │                │
│                    │     │ fileId (FK)  │──┤                           │                │
│                    │     └──────────────┘  │                           │                │
│                    │                       │                           │                │
│  ┌──────────────┐  │     ┌──────────────┐  │     ┌──────────────────┐  │                │
│  │   res_file   │◄─┘     │   res_file   │◄─┘     │  booking_items   │  │                │
│  ├──────────────┤        │ (shared tbl) │        ├──────────────────┤  │                │
│  │ id (PK)      │        └──────────────┘        │ id (PK)          │  │                │
│  │ fileName     │                                │ bookingId (FK)   │◄─┼──┐             │
│  │ fileType     │                                │ ticketTierId(FK) │──┘  │             │
│  │ fileData     │                                │ quantity         │     │             │
│  │ fileSize     │                                │ priceAtBooking   │     │             │
│  │ isDeleted    │                                └──────────────────┘     │             │
│  └──────────────┘                                                         │             │
│                                                                           │             │
│  ┌───────────────────────┐        ┌──────────────┐                       │             │
│  │ idempotency_records   │        │   bookings   │                       │             │
│  ├───────────────────────┤        ├──────────────┤                       │             │
│  │ id (PK)               │        │ id (PK)      │◄──────────────────────┘             │
│  │ idempotencyKey (UQ)   │───────>│ userId (FK)  │──> users                             │
│  │ userId                │        │ eventId (FK) │──> events                            │
│  │ eventId               │        │ totalAmount  │                                      │
│  │ status                │        │ status (enum)│                                      │
│  │ bookingId             │        │ expiresAt    │                                      │
│  └───────────────────────┘        └──────────────┘                                      │
│                                                                                          │
│  ┌────────────────────────────┐        ┌──────────────────┐                             │
│  │ user_event_interactions    │        │ notification_log │                             │
│  ├────────────────────────────┤        ├──────────────────┤                             │
│  │ id (PK)                    │        │ id (PK)          │                             │
│  │ userId (FK) ──> users      │        │ idempotencyKey(UQ)│                            │
│  │ eventId (FK) ──> events    │        │ userId           │                             │
│  │ interactionType            │        │ eventId          │                             │
│  │ score                      │        │ recipientEmail   │                             │
│  │ UQ(user_id,event_id,type)  │        │ status (SENT/FAIL)│                            │
│  └────────────────────────────┘        └──────────────────┘                             │
│                                                                                          │
└──────────────────────────────────────────────────────────────────────────────────────────┘
```

### 3.3. Chi tiết từng bảng

#### Bảng `users` (user_service chủ quản)

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | BIGSERIAL | PK | ID tự tăng |
| `username` | VARCHAR(255) | NOT NULL, UNIQUE | Tên đăng nhập |
| `password` | VARCHAR(255) | NOT NULL | Mật khẩu mã hóa BCrypt |
| `email` | VARCHAR(255) | NOT NULL, UNIQUE | Email (dùng để đăng nhập + nhận thông báo) |
| `role` | ENUM | NOT NULL | `USER`, `ORGANIZER`, `ADMIN` |
| `is_verified` | BOOLEAN | DEFAULT false | Trạng thái xác thực email |
| `otp` | VARCHAR(10) | NULL | Mã OTP 6 chữ số gửi qua email |
| `otp_expiry` | TIMESTAMP | NULL | Thời hạn OTP (10 phút) |
| `access_token` | VARCHAR(5000) | NULL | JWT access token (lưu trong DB, không stateless) |
| `refresh_token` | VARCHAR(5000) | NULL | JWT refresh token |
| `file_id` | BIGINT | FK → res_file.id | Ảnh đại diện |
| `created_at` | TIMESTAMP | NOT NULL | `@CreationTimestamp` |
| `updated_at` | TIMESTAMP | | `@UpdateTimestamp` |
| `is_deleted` | VARCHAR(1) | DEFAULT 'N' | Soft delete flag ('Y'/'N') |

#### Bảng `events` (event_catalog_service chủ quản)

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | BIGSERIAL | PK | ID tự tăng |
| `title` | VARCHAR(255) | NOT NULL | Tiêu đề sự kiện |
| `description` | TEXT | NOT NULL | Mô tả chi tiết |
| `location` | VARCHAR(255) | NOT NULL | Địa điểm tổ chức |
| `event_date` | TIMESTAMP | NOT NULL | Ngày giờ diễn ra sự kiện |
| `event_status` | ENUM | NOT NULL | `DRAFT`, `PUBLISHED`, `CANCELLED`, `COMPLETED` |
| `publish_status` | ENUM | DEFAULT 'PUBLISHED' | `DRAFT`, `SCHEDULED`, `PUBLISHED` |
| `publish_at` | TIMESTAMP | NULL | Thời gian tự động publish (nếu SCHEDULED) |
| `category` | VARCHAR(100) | NULL | Danh mục: Music, Technology, Education, Gaming, Sports, Business, Arts, Food, Health, Other |
| `currency` | VARCHAR(10) | DEFAULT 'USD' | Tiền tệ: USD, VND, EUR, JPY, GBP, AUD, CAD, SGD, KRW |
| `organizer_id` | BIGINT | FK → users.id | Người tổ chức sự kiện |
| `file_id` | BIGINT | FK → res_file.id | Ảnh bìa sự kiện |

> **Dual-Status Model**: `eventStatus` (trạng thái nghiệp vụ) và `publishStatus` (trạng thái hiển thị) là hai chiều độc lập. Một event có thể `eventStatus=DRAFT` nhưng `publishStatus=SCHEDULED`. Scheduler tự động chuyển `publishStatus=SCHEDULED` → `PUBLISHED` khi `publishAt < now`.

#### Bảng `ticket_tiers` (event_catalog_service + booking_service dùng chung)

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | BIGSERIAL | PK | ID tự tăng |
| `event_id` | BIGINT | FK → events.id, NOT NULL | Sự kiện chứa loại vé này |
| `tier_name` | VARCHAR(255) | NOT NULL | Tên loại vé (VD: "VIP", "Regular", "Early Bird") |
| `price` | DOUBLE | NOT NULL | Giá vé |
| `total_quantity` | INTEGER | | Tổng số vé ban đầu |
| `available_quantity` | INTEGER | | Số vé còn lại (được giảm khi có booking, khôi phục khi hủy) |
| `version` | INTEGER | `@Version` | Optimistic lock — tăng mỗi lần update |

> **Quan trọng**: Đây là bảng được truy cập đồng thời cao nhất. `event_catalog_service` tạo/sửa ticket tiers; `booking_service` giảm/khôi phục `available_quantity`.

#### Bảng `bookings` (booking_service)

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | BIGSERIAL | PK | Mã đơn đặt vé |
| `user_id` | BIGINT | FK → users.id, NOT NULL | Người đặt vé |
| `event_id` | BIGINT | FK → events.id, NOT NULL | Sự kiện được đặt |
| `total_amount` | DECIMAL | NOT NULL | Tổng tiền đơn hàng |
| `status` | ENUM | NOT NULL | `PENDING`, `PAID`, `CANCELLED`, `EXPIRED` |
| `created_at` | TIMESTAMP | NOT NULL | `@CreationTimestamp` |
| `expires_at` | TIMESTAMP | | Thời gian hết hạn (createdAt + 10 phút) |

#### Bảng `booking_items` (booking_service)

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | BIGSERIAL | PK | |
| `booking_id` | BIGINT | FK → bookings.id, NOT NULL | Đơn hàng chứa item này |
| `ticket_tier_id` | BIGINT | FK → ticket_tiers.id, NOT NULL | Loại vé |
| `quantity` | INTEGER | NOT NULL | Số lượng đặt |
| `price_at_booking` | DOUBLE | | Giá vé tại thời điểm đặt (snapshot) |

> **Lý do snapshot giá**: `price_at_booking` lưu giá tại thời điểm đặt, không JOIN với `ticket_tiers.price`. Nếu organizer thay đổi giá vé sau đó, các đơn hàng cũ không bị ảnh hưởng.

#### Bảng `idempotency_records` (booking_service)

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | BIGSERIAL | PK | |
| `idempotency_key` | VARCHAR(64) | UNIQUE, NOT NULL | UUID chống trùng lặp request |
| `user_id` | BIGINT | | |
| `event_id` | BIGINT | | |
| `status` | VARCHAR(50) | | `PROCESSING`, `COMPLETED`, `FAILED`, `DEAD_LETTER` |
| `booking_id` | BIGINT | | Kết quả booking (set khi COMPLETED) |

#### Bảng `user_event_interactions` (recommendation_service)

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | BIGSERIAL | PK | |
| `user_id` | BIGINT | NOT NULL | FK → users.id |
| `event_id` | BIGINT | NOT NULL | FK → events.id |
| `interaction_type` | VARCHAR(20) | NOT NULL | `BOOKING`, `VIEW`, `CLICK`, v.v. |
| `score` | DOUBLE | | Trọng số tương tác (hiện tại: 1.0) |
| `created_at` | TIMESTAMP | | `@CreationTimestamp` |
| **Unique Constraint** | `(user_id, event_id, interaction_type)` | | Mỗi user chỉ có một record cho mỗi loại tương tác với một event |

#### Bảng `notification_log` (notification_service)

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | BIGSERIAL | PK | |
| `idempotency_key` | VARCHAR(128) | UNIQUE, NOT NULL | Chống gửi trùng email |
| `user_id` | BIGINT | NOT NULL | Người nhận |
| `event_id` | BIGINT | NOT NULL | Sự kiện liên quan |
| `event_title` | VARCHAR(255) | | Tiêu đề sự kiện (snapshot) |
| `recipient_email` | VARCHAR(255) | | Email người nhận |
| `sent_at` | TIMESTAMP | | Thời gian gửi |
| `status` | VARCHAR(20) | | `SENT` hoặc `FAILED` |
| `error_message` | VARCHAR(500) | | Chi tiết lỗi nếu FAILED |

### 3.4. Cơ chế tối ưu và bảo vệ dữ liệu

#### 3.4.1. Chống bán quá vé (Overselling Prevention) — Chiến lược khóa 5 tầng

Đây là cơ chế quan trọng nhất của hệ thống, đảm bảo không bán vượt quá `available_quantity` của mỗi ticket tier.

| Tầng | Cơ chế | Công nghệ | Mô tả |
|---|---|---|---|
| **1. Redis Distributed Lock** | Khóa phân tán | Redisson `RLock` | Khóa theo `ticketTierId`. `tryLock(3s wait, 10s lease)`. Đảm bảo chỉ 1 consumer xử lý 1 ticket tier tại một thời điểm. |
| **2. DB Pessimistic Lock** | Khóa dòng DB | JPA `@Lock(PESSIMISTIC_WRITE)` | `SELECT ... FOR UPDATE` trên dòng `ticket_tiers`. Dùng cho sync path. |
| **3. DB Optimistic Lock** | Phiên bản dòng | JPA `@Version` | Cột `version` tự động tăng. Nếu 2 transaction cùng đọc rồi ghi, transaction thứ 2 sẽ fail với `OptimisticLockException`. |
| **4. Kafka Idempotency** | Khóa trùng lặp | Redis `SETNX` + DB unique constraint | Redis SETNX (TTL 5 phút) kiểm tra nhanh, DB unique constraint trên `idempotency_key` bảo vệ dài hạn. |
| **5. Kafka Retry + DLQ** | Xử lý lại khi lỗi | `@RetryableTopic` | 4 lần retry với exponential backoff. Sau 4 lần thất bại → DLQ để xử lý thủ công. |

**Luồng xử lý đặt vé đầy đủ (async path):**

```
1. Client POST /booking/v1/bookings + JWT token
2. Gateway xác thực JWT, inject X-User-Id header
3. BookingController.createBooking():
   ├── Tạo idempotencyKey (UUID)
   ├── Redis SETNX(idempotencyKey, "PROCESSING", TTL=5min)
   │   └── Nếu key đã tồn tại → 409 Duplicate
   ├── Xây dựng BookingMessage
   ├── BookingProducer.send() → Kafka "booking-requests" (key = ticketTierId)
   └── Trả về 202 Accepted
4. BookingConsumer.consume():
   ├── Kiểm tra idempotency: existsByIdempotencyKey()?
   │   └── Nếu có → skip + ack
   ├── Ghi idempotency record (PROCESSING)
   ├── Với mỗi booking item:
   │   ├── lock = Redisson.getLock("lock:ticket:tier:" + ticketTierId)
   │   ├── lock.tryLock(3s, 10s)
   │   │   └── Nếu không acquire được → throw (retry)
   │   ├── deductWithRetry(ticketTierId, quantity):
   │   │   ├── SELECT availableQuantity FROM ticket_tiers WHERE id = ?
   │   │   ├── IF availableQuantity < quantity → InsufficientTicketsException (không retry)
   │   │   ├── UPDATE ticket_tiers SET availableQuantity = availableQuantity - quantity
   │   │   │   WHERE id = ? AND version = ? (optimistic lock check)
   │   │   └── Retry tối đa 3 lần với backoff 50ms nếu optimistic lock fail
   │   ├── BookingPersistenceService.persistBooking() (REQUIRES_NEW transaction)
   │   │   ├── INSERT INTO bookings (...)
   │   │   └── INSERT INTO booking_items (...)
   │   └── lock.unlock()
   ├── Update idempotency record (COMPLETED)
   └── BookingEventProducer.send(BookingEventMessage) → Kafka "booking-events"
5. Client poll GET /booking/v1/bookings/{idempotencyKey}/status để lấy kết quả
```

#### 3.4.2. Booking Expiry Scheduler

- Chạy mỗi 60 giây (`@Scheduled(fixedRate=60000)`)
- Tìm tất cả `bookings` có `status=PENDING` và `expiresAt < now`
- Chuyển `status` → `EXPIRED`
- **Hoàn vé**: Tăng lại `available_quantity` cho từng `ticket_tier` tương ứng
- Gửi `BookingEventMessage(status=EXPIRED)` qua Kafka

#### 3.4.3. Chiến lược đọc dữ liệu

- **Specification Pattern** (event_catalog): Xây dựng `WHERE` clause động dựa trên các filter (keyword, category, status, date range) sử dụng JPA Criteria API
- **Batch fetching**: TicketTiers được fetch theo batch (`WHERE event_id IN (...)`) để tránh N+1 query
- **Redis Cache** (recommendation): Recommendation results được cache với TTL 1 giờ
- **In-Memory Matrix** (recommendation): Ma trận tương tác user-event được refresh mỗi 60 giây trong bộ nhớ

---

## 4. Phát triển Backend

### 4.1. Công nghệ và Framework

| Thành phần | Công nghệ | Phiên bản |
|---|---|---|
| **Ngôn ngữ** | Java | 17 |
| **Framework** | Spring Boot | 3.2.5 |
| **Microservices** | Spring Cloud (Gateway, Netflix Eureka) | 2023.0.2 |
| **ORM** | Spring Data JPA / Hibernate | 6.4 |
| **Message Broker** | Apache Kafka | 7.7.1 (Confluent) |
| **Cache & Lock** | Redis / Redisson | 7-alpine / 3.27.2 |
| **Resilience** | Resilience4j | 2.2.0 |
| **Monitoring** | Micrometer + Prometheus | (booking service) |
| **API Documentation** | Springdoc OpenAPI (Swagger UI) | 2.3.0 |
| **Object Mapping** | MapStruct | 1.5.5 |
| **Authentication** | jjwt (JWT) | 0.12.3 |
| **Excel Export** | Apache POI (poi-ooxml) | 5.2.5 |
| **HTTP Client** | Spring RestTemplate | (built-in) |
| **Build** | Apache Maven (Wrapper) | mvnw per service |

### 4.2. User Service (Port 8081)

**Package:** `hus.vuhso.user_service`
**Trách nhiệm:** Xác thực, đăng ký, quản lý hồ sơ người dùng, quản lý người dùng (Admin), cung cấp API nội bộ cho các service khác.

#### 4.2.1. Đăng ký (`POST /user/v1/auth/register`)

```
Luồng xử lý:
1. Client gửi { username, email, password, role }
2. Kiểm tra username/email chưa tồn tại → nếu trùng: 409 Conflict
3. Mã hóa password bằng BCrypt
4. Tạo bản ghi User với isVerified=false
5. Sinh mã OTP 6 chữ số ngẫu nhiên, set otpExpiry = now + 10 phút
6. Gọi Notification Service HTTP POST /api/notification/send-email
   với template "Xác thực email" chứa mã OTP
7. Trả về AuthResponse { id, username, role, email }
```

#### 4.2.2. Xác thực email (`POST /user/v1/auth/verify-email`)

```
1. Client gửi { email, otp }
2. Tìm User theo email
3. Kiểm tra otp khớp và otpExpiry > now
   ├── Nếu sai OTP → 400 Bad Request
   └── Nếu hết hạn → 400 OTP expired
4. Set isVerified = true, xóa otp và otpExpiry
5. Trả về success
```

#### 4.2.3. Đăng nhập (`POST /user/v1/auth/login`)

```
1. Client gửi { username, password }
2. CustomUserDetailsService.loadUserByUsername(username)
3. Kiểm tra password (BCrypt.matches)
4. Kiểm tra isVerified = true → nếu false: 401 Email not verified
5. JwtService tạo access token (15 phút) và refresh token (24 giờ):
   - Claims: userId, role, subject=username
   - Ký bằng HMAC-SHA256 với secret key (từ application.yaml)
6. Lưu accessToken và refreshToken vào DB (cột access_token, refresh_token)
7. Trả về AuthResponse { id, username, role, email, accessToken, refreshToken }
```

#### 4.2.4. Làm mới token (`POST /user/v1/auth/refresh`)

```
1. Client gửi { refreshToken }
2. Giải mã và xác thực refresh token
3. Tạo access token mới (15 phút)
4. Cập nhật access_token trong DB
5. Trả về access token mới
```

#### 4.2.5. Quản lý hồ sơ

| Endpoint | Method | Mô tả | Auth |
|---|---|---|---|
| `/users/get-profile` | GET | Lấy thông tin user hiện tại (từ X-User-Id header) | USER+ |
| `/users/update-profile` | PUT | Cập nhật email, avatar (fileId) | USER+ |
| `/auth/change-password` | PUT | Đổi mật khẩu (yêu cầu oldPassword) | USER+ |

#### 4.2.6. Quản lý người dùng (Admin)

| Endpoint | Method | Mô tả | Auth |
|---|---|---|---|
| `/admin/get-all-users` | GET | Danh sách tất cả users | ADMIN |
| `/admin/get-user-by-id?id={id}` | GET | Chi tiết user theo ID | ADMIN |
| `/admin/delete-user-by-id?id={id}` | DELETE | Xóa user | ADMIN |

#### 4.2.7. API nội bộ (Internal)

| Endpoint | Method | Mô tả | Auth |
|---|---|---|---|
| `/internal/users/batch` | POST | Tra cứu thông tin nhiều user theo danh sách ID. Body: `[id1, id2, ...]`. Trả về `Map<Long, UserProfileResponse>`. Dùng cho service-to-service communication. | permitAll |

Đường dẫn `/user/v1/internal/**` được cấu hình `permitAll()` trong SecurityConfig, cho phép các service khác gọi trực tiếp không cần JWT token.

#### 4.2.8. Ảnh đại diện (FileService)

- Upload ảnh qua `multipart/form-data`
- Tự động resize (max 1200x1200px), nén JPEG quality 0.7
- Tự động sửa EXIF orientation
- Soft delete (set `isDeleted='Y'`)
- Hỗ trợ định dạng: PNG, JPEG, GIF, WEBP

### 4.3. Event Catalog Service (Port 8082)

**Package:** `hus.vuhso.event_catalog_service`
**Trách nhiệm:** CRUD sự kiện, quản lý ticket tiers, tìm kiếm và lọc sự kiện, tự động publish.

#### 4.3.1. Danh sách sự kiện (`GET /event/v1/events`)

Tham số query hỗ trợ:

| Param | Kiểu | Mặc định | Mô tả |
|---|---|---|---|
| `location` | String | — | Lọc theo địa điểm (LIKE, không phân biệt hoa thường) |
| `dateFrom` | ISO 8601 String | — | Lọc từ ngày |
| `dateTo` | ISO 8601 String | — | Lọc đến ngày |
| `page` | int | 0 | Số trang (0-based) |
| `size` | int | 10 | Số item mỗi trang |
| `category` | String | — | Lọc theo danh mục |
| `status` | String | — | Lọc theo eventStatus |
| `q` | String | — | Tìm kiếm full-text (title, description, location) |

**Luồng xử lý:**
1. Controller nhận params → EventSpecification.build(params)
2. Specification được dùng để tạo JPA Criteria query động:
   - `LIKE %keyword%` trên title, description, location
   - `=` trên category, status, publishStatus
   - `BETWEEN` trên eventDate
3. Nếu `X-Role=ORGANIZER` và `X-User-Id` được set → tự động thêm filter `organizerId = userId` (auto-scoping)
4. JpaRepository.findAll(Specification, Pageable) → PagedResponse
5. Trước khi trả về, batch-fetch ticket tiers: `WHERE event_id IN (id1, id2, ...)`
6. MapStruct chuyển Entity → Response DTO

#### 4.3.2. Tạo sự kiện (`POST /event/v1/events`)

**Auth:** ADMIN hoặc ORGANIZER
**Body:** `{ title, description, location, eventDate, eventStatus, publishStatus, publishAt, category, currency, fileId }`

```
Luồng xử lý:
1. Xác thực role từ X-Role header (ADMIN hoặc ORGANIZER)
2. Validate input: title, description, location, eventDate bắt buộc
3. Set organizerId = X-User-Id
4. Nếu publishStatus = SCHEDULED và publishAt được set:
   - eventStatus = DRAFT
   - Scheduler sẽ tự publish tại publishAt
5. Nếu eventStatus = PUBLISHED:
   - set publishStatus = PUBLISHED
6. Lưu event vào DB
7. Gửi NewEventMessage → Kafka topic "new-events"
   (để recommendation_service gợi ý cho người dùng)
8. Trả về EventResponse
```

#### 4.3.3. Quản lý Ticket Tiers

| Endpoint | Method | Mô tả |
|---|---|---|
| `/events/{eventId}/tiers` | POST | Thêm nhiều ticket tier (body: array `{ tierName, price, totalQuantity }`) |
| `/events/{eventId}/tiers/{tierId}` | PUT | Sửa ticket tier |
| `/events/{eventId}/tiers/{tierId}` | DELETE | Xóa ticket tier |

#### 4.3.4. Tự động publish sự kiện

- **Scheduler:** `@Scheduled(fixedDelay=60000)` — chạy mỗi 60 giây
- Tìm tất cả event có `publishStatus = SCHEDULED` và `publishAt < now`
- Set `publishStatus = PUBLISHED`, `eventStatus = PUBLISHED`

#### 4.3.5. Quản lý ảnh sự kiện

- Upload ảnh bìa qua `/event/v1/files/upload`
- Cùng FileService logic với user_service (resize, nén, EXIF, soft delete)

### 4.4. Booking Service (Port 8083)

**Package:** `hus.vuhso.booking_service`
**Trách nhiệm:** Đặt vé (async + sync), thanh toán, hủy vé, quản lý hết hạn đơn hàng, thống kê dashboard (Admin + Organizer), xuất báo cáo Excel.

Đây là service phức tạp nhất với chiến lược khóa đa tầng (đã mô tả chi tiết ở mục 3.4.1).

#### 4.4.1. Đặt vé (`POST /booking/v1/bookings`)

**Auth:** USER (có JWT)
**Body:** `{ eventId, items: [{ ticketTierId, quantity }] }`

```
Controller (async path):
1. Đọc X-User-Id từ header
2. Tạo idempotencyKey = UUID.randomUUID()
3. Redis SETNX(idempotencyKey, "PROCESSING", 5min)
   └── Nếu false → 409 "Duplicate booking request"
4. Tạo BookingMessage { idempotencyKey, userId, eventId, items, partitionTicketTierId }
5. KafkaTemplate.send("booking-requests", ticketTierId, message)
6. Trả về 202 Accepted { message: "Processing", idempotencyKey }
```

**Consumer xử lý:** (đã mô tả chi tiết ở 3.4.1)

#### 4.4.2. Kiểm tra trạng thái (`GET /booking/v1/bookings/{idempotencyKey}/status`)

Client poll endpoint này để lấy kết quả đặt vé:

```
1. Tra cứu IdempotencyRecord theo idempotencyKey
2. Nếu status = COMPLETED → trả về bookingId
3. Nếu status = PROCESSING → trả về "Still processing"
4. Nếu status = FAILED/DEAD_LETTER → trả về lỗi
```

#### 4.4.3. Thanh toán (`POST /booking/v1/payments/confirm?bookingId={id}`)

```
1. Kiểm tra booking tồn tại
2. Kiểm tra status = PENDING và expiresAt > now
3. Set status = PAID, expiresAt = null
4. BookingEventProducer.send(PAID) → Kafka "booking-events"
5. Trả về PaymentResponse { bookingId, transactionId, amount, status }
```

#### 4.4.4. Hủy đơn (`PUT /booking/v1/bookings/{id}/cancel`)

```
1. Kiểm tra booking tồn tại và status = PENDING
2. Với mỗi BookingItem:
   ├── Khóa pessimistic ticket_tiers (SELECT FOR UPDATE)
   ├── availableQuantity += quantity (hoàn vé)
   └── Lưu ticket_tiers
3. Set status = CANCELLED
4. BookingEventProducer.send(CANCELLED) → Kafka
```

#### 4.4.5. Hết hạn tự động (BookingExpiryScheduler)

- `@Scheduled(fixedRate=60000)` — mỗi 60 giây
- Tìm PENDING bookings có `expiresAt < now`
- Set status = EXPIRED, hoàn vé (availableQuantity += quantity)
- Gửi BookingEventMessage(EXPIRED)

#### 4.4.6. Dashboard Analytics (Admin)

| Endpoint | Mô tả |
|---|---|
| `GET /booking/v1/admin/dashboard/overview` | Tổng quan: totalBookings, paidBookings, pendingBookings, cancelledBookings, expiredBookings, totalRevenue, bookingsByDay, topBookedEvents |
| `GET /booking/v1/admin/dashboard/revenue` | Doanh thu: totalRevenue, revenueByDay, revenueByEvent |

#### 4.4.7. Organizer Analytics & Attendee Management

Các endpoint phục vụ role ORGANIZER, cho phép nhà tổ chức theo dõi thống kê đặt vé và quản lý danh sách người tham dự cho các sự kiện của mình.

| Endpoint | Method | Mô tả |
|---|---|---|
| `/organizer/statistics?eventIds=1,2,3` | GET | Thống kê tổng hợp cho danh sách event: totalBookings, paidBookings, pendingBookings, cancelledBookings, expiredBookings, totalRevenue, bookingsByEvent, bookingsByDay, revenueByEvent |
| `/organizer/events/{eventId}/attendees` | GET | Danh sách người đặt vé cho một sự kiện (kèm username, email lấy từ user_service qua batch API) |
| `/organizer/events/{eventId}/attendees/export` | GET | Xuất file Excel (.xlsx) danh sách người đặt vé — trả về binary stream |

**Luồng xử lý attendee list:**

```
1. Frontend gọi GET /booking/v1/organizer/events/{eventId}/attendees qua Gateway
2. OrganizerController nhận eventId
3. Truy vấn BookingRepository.findByEventId(eventId) → List<Booking>
4. Gom các userId duy nhất từ danh sách booking
5. Gọi batch API: POST {userServiceUrl}/user/v1/internal/users/batch với body [userId1, userId2, ...]
6. Map từng Booking → OrganizerAttendeeDTO:
   - bookingId, userId, status, totalAmount, createdAt từ Booking
   - userName, email từ kết quả batch user lookup
   - ticketInfo tổng hợp từ Booking.items (VD: "Tier#3 x2, Tier#5 x1")
7. Trả về List<OrganizerAttendeeDTO>
```

**Luồng xuất Excel:**

```
1. Tương tự bước 1-6 ở trên để lấy danh sách attendee đã enrich
2. ExcelExportService tạo workbook với Apache POI:
   - Sheet "Attendees"
   - Dòng tiêu đề: Event name
   - Header row: Booking ID, User ID, Username, Email, Status, Amount, Ticket Info, Created At
   - Data rows có style border + auto-size column
3. Trả về byte[] với Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet
4. Frontend nhận blob, tạo object URL và trigger download qua thẻ <a>
```

### 4.5. Recommendation Service (Port 8084)

**Package:** `hus.vuhso.recommendation_service`
**Trách nhiệm:** Gợi ý sự kiện cho người dùng dựa trên Collaborative Filtering.

#### 4.5.1. API Gợi ý (`GET /api/v1/recommendations/{userId}?limit=10`)

Trả về danh sách event IDs được gợi ý cho user.

#### 4.5.2. Thuật toán Collaborative Filtering

**Lớp `UserBasedCollaborativeFilter.java` — User-Based CF với Cosine Similarity:**

```
Bước 1: Xây dựng ma trận tương tác
  Input: List<UserEventInteraction> từ DB hoặc cache
  Output: Map<userId, Set<eventId>>

Bước 2: Tìm người dùng tương tự (cho target user)
  Với mỗi user khác:
    - Tính Cosine Similarity:
      cos(A,B) = |A ∩ B| / sqrt(|A| * |B|)
    - Tính Jaccard:
      jaccard(A,B) = |A ∩ B| / |A ∪ B|
    - Similarity kết hợp:
      score = 0.7 * cos(A,B) + 0.3 * jaccard(A,B)

Bước 3: Lọc và giới hạn
  - Chỉ giữ người dùng có similarity > 0 và ít nhất 2 event chung
  - Lấy top 20 người dùng tương tự nhất

Bước 4: Tính điểm cho candidate events
  Với mỗi event từ người dùng tương tự (chưa có trong lịch sử target):
    - weight = SUM(similarity_score của từng similar user đã tương tác với event này)
    - Category Boost: nếu event.category trùng với category ưa thích của user → weight *= 1.5

Bước 5: Sắp xếp và trả về top N
```

#### 4.5.3. Chiến lược cache 3 tầng

| Tầng | Công nghệ | TTL / Refresh | Mô tả |
|---|---|---|---|
| **Hot Cache** | Redis (`StringRedisTemplate`) | TTL 1 giờ | Key: `rec:user:{userId}`, Value: "1,3,5,7" (comma-separated event IDs). Tra cứu O(1). |
| **Warm Cache** | In-Memory `Map<Long, Set<Long>>` | Refresh mỗi 60 giây (`@Scheduled`) | Ma trận user-event được rebuild từ DB và lưu trong RAM. |
| **Cold Storage** | PostgreSQL | Truy vấn trực tiếp | `UserEventInteractionRepository.findAll()` — dùng khi cache miss hoặc refresh. |

**Luồng lookup:**
```
getRecommendations(userId, topN):
  ├── Redis GET "rec:user:{userId}"
  │   └── Cache hit → parse "1,3,5,7" → trả về (HOT)
  ├── In-memory matrix có userId?
  │   └── Có → computeRecommendations() → cache vào Redis → trả về (WARM)
  └── Không có trong matrix → query DB → build matrix → compute → cache → trả về (COLD)
```

#### 4.5.4. Cold Start — Người dùng mới

Khi user chưa có tương tác nào:
- Trả về các sự kiện phổ biến nhất (sắp xếp theo tần suất tương tác)
- Loại trừ các event mà user đã tương tác (nếu có)

#### 4.5.5. Kafka Consumer

Lắng nghe 2 topic với manual acknowledgment:

**`booking-events`:**
- Chỉ xử lý message có `status=PAID`
- Upsert `UserEventInteraction(userId, eventId, "BOOKING", score=1.0)`
- Invalidate Redis cache: `DELETE rec:user:{userId}`

**`new-events`:**
- Trigger `NotificationTriggerService.triggerForNewEvent(eventId)`
- Lấy tất cả user có role USER từ DB
- Với mỗi user:
  - Kiểm tra Redis dedup: `notify:triggered:{userId}:{eventId}` (TTL 7 ngày)
  - Nếu chưa được thông báo → gửi `NotificationMessage` vào Kafka topic `notification-requests`
  - Nếu user không có email → dùng email mặc định

#### 4.5.6. Startup Notification Listener

Khi service khởi động (`ApplicationReadyEvent`):
- Gửi HTTP POST đến notification service: `http://localhost:8085/api/notification/send-email`
- Thông báo admin email rằng recommendation service đã khởi động
- Exception được catch và log ở WARN (không retry)

### 4.6. Notification Service (Port 8085)

**Package:** `hus.vuhso.notification_service`
**Trách nhiệm:** Gửi email (xác thực OTP, booking confirm, new event alert).

#### 4.6.1. Gửi email (`POST /api/notification/send-email`)

```
1. Nhận request { to, subject, body }
2. Kiểm tra idempotency (Redis SETNX)
3. JavaMailSender.send():
   - Host: smtp.gmail.com (configurable)
   - Port: 587 (STARTTLS)
   - Auth: username/password từ .env
4. Ghi NotificationLog (SENT hoặc FAILED)
```

#### 4.6.2. Kafka Consumer

Lắng nghe topic `notification-requests`:
- Nhận `NotificationMessage` từ recommendation_service
- Gửi email thông báo sự kiện mới
- Dedup qua Redis + DB

#### 4.6.3. Cấu hình mail

Các biến môi trường trong `.env`:

| Biến | Mặc định | Mô tả |
|---|---|---|
| `MAIL_HOST` | `smtp.gmail.com` | SMTP server |
| `MAIL_PORT` | `587` | SMTP port |
| `MAIL_USERNAME` | — | Tài khoản email |
| `MAIL_PASSWORD` | — | Mật khẩu ứng dụng |
| `MAIL_SMTP_AUTH` | `true` | SMTP authentication |
| `MAIL_STARTTLS` | `true` | STARTTLS |
| `MAIL_FROM` | `nv.vuhso@gmail.com` | Địa chỉ gửi |

### 4.7. Gateway Service (Port 8888)

**Package:** `hus.vuhso.gateway_service`
**Trách nhiệm:** Entry point duy nhất cho toàn bộ hệ thống. Xác thực JWT, route dispatch.

#### 4.7.1. JWT Authentication Filter

`JwtAuthenticationFilter` implements `GlobalFilter, Ordered`:

```
Với mỗi request:
1. Lấy path từ request
2. Nếu path nằm trong PUBLIC_PATHS → cho qua (không kiểm tra token)
3. Lấy Authorization header (Bearer token)
4. JwtService.validateToken(token):
   ├── Giải mã bằng secret key
   ├── Kiểm tra expiration
   └── Extract claims: userId, username, role
5. Nếu token không hợp lệ → 401 Unauthorized
6. Nếu token hợp lệ → inject headers vào request:
   ├── Authorization: "Bearer " + token
   ├── X-User-Id: userId (Long)
   ├── X-Username: username (String)
   └── X-Role: role (String)
7. Pass request đến route tương ứng
```

#### 4.7.2. Route Configuration

Định nghĩa trong `RouteConfig.java` dưới dạng `RouteLocator` bean:

```java
@Bean
public RouteLocator routeLocator(RouteLocatorBuilder builder) {
    return builder.routes()
        .route("user_auth", r -> r.path("/user/v1/auth/**").uri(appServices.getUser()))
        .route("user_service", r -> r.path("/user/v1/users/**", "/user/v1/admin/**").uri(appServices.getUser()))
        .route("event_service", ...)
        .route("booking_service", r -> r.path(
            "/booking/v1/bookings/**",
            "/booking/v1/payments/**",
            "/booking/v1/admin/**",
            "/booking/v1/organizer/**"
        ).uri(appServices.getBooking()))
        .build();
}
```

Backend URIs được cấu hình trong `application.yaml`:
```yaml
app:
  services:
    user: http://localhost:8081
    event: http://localhost:8082
    booking: http://localhost:8083
```

### 4.8. Eureka Service (Port 8761)

**Package:** `hus.vuhso.eureka_service`
**Trách nhiệm:** Service Discovery — tất cả các service đăng ký khi khởi động.

- `@EnableEurekaServer`
- Dashboard UI tại `http://localhost:8761` (hiển thị danh sách service đã đăng ký, trạng thái)

### 4.9. Shared Libraries

#### vuhso-common

- **Parent:** `event-ticketing-system-parent` (Spring Boot 3.2.5)
- **Nội dung:** DTOs dùng chung (`BookingEventMessage`, `NewEventMessage`, `NotificationMessage`), exceptions (`InsufficientTicketsException`, `DuplicateBookingException`), constants, MapStruct mappers
- **Tích hợp:** Được include trong parent POM modules

#### vuhso-data

- **Parent:** `spring-boot-starter-parent` (Spring Boot 4.0.5 — **độc lập với project**)
- **Nội dung:** JPA entities và repositories dùng chung
- **Lưu ý:** KHÔNG nằm trong parent POM modules → phải build riêng với `./mvnw`

---

## 5. Phát triển Frontend

### 5.1. Công nghệ và Thư viện

| Thành phần | Công nghệ | Phiên bản |
|---|---|---|
| **Framework UI** | React | 19.2.5 |
| **Ngôn ngữ** | TypeScript | 6.0.2 |
| **Build tool** | Vite | 8.0.10 |
| **Routing** | React Router DOM | 7.6.2 |
| **State Management** | Zustand | 5.0.5 |
| **HTTP Client** | Axios | 1.9.0 |
| **CSS Framework** | Tailwind CSS | 3.4.17 |
| **Charts** | Recharts | 3.8.1 |
| **i18n** | i18next + react-i18next | 26.0.8 |
| **Linting** | ESLint | 10.2.1 |
| **Type Checking** | TypeScript Compiler (tsc) | 6.0.2 |

> **Lưu ý:** README ghi "Vue.js" nhưng thực tế là **React 19 + TypeScript**.

### 5.2. Cấu trúc thư mục

```
frontend/event_ticket/src/
├── main.tsx                        # Entry point
├── App.tsx                         # Router + AppShell + Route Guards
├── App.css
├── index.css                       # Tailwind directives
├── assets/                         # Static assets
├── components/
│   ├── AdminLayout.tsx             # Admin sidebar + Outlet
│   ├── OrganizerLayout.tsx         # Organizer sidebar + Outlet
│   ├── AddressInput.tsx            # OpenStreetMap geocoding autocomplete
│   └── LanguageSwitcher.tsx        # Ngôn ngữ (en/vi) toggle
├── contexts/
│   └── ToastContext.tsx            # Global toast notification
├── i18n/
│   ├── index.ts                    # i18next config
│   └── locales/
│       ├── en.json                 # English translations
│       └── vi.json                 # Vietnamese translations
├── pages/
│   ├── LoginPage.tsx
│   ├── RegisterPage.tsx
│   ├── VerifyEmailPage.tsx
│   ├── EventsPage.tsx              # Discovery
│   ├── EventDetailPage.tsx
│   ├── MyBookingsPage.tsx
│   ├── BookingDetailPage.tsx
│   ├── ProfilePage.tsx
│   ├── ChangePasswordPage.tsx
│   ├── DashboardPage.tsx           # Admin dashboard overview
│   ├── BookingAnalyticsPage.tsx    # Admin analytics
│   ├── RevenuePage.tsx             # Admin revenue charts
│   ├── AdminUsersPage.tsx          # Admin user management
│   ├── MonitoringPage.tsx          # Admin service health
│   ├── AdminEventsPage.tsx         # Event CRUD (Admin + Organizer)
│   ├── OrganizerDashboardPage.tsx   # Organizer overview
│   ├── OrganizerAttendeesPage.tsx  # Organizer attendee list + Excel export
│   └── OrganizerStatisticsPage.tsx # Organizer booking statistics & charts
├── services/
│   └── api.ts                      # Axios instances + API functions
├── stores/
│   └── authStore.ts                # Zustand auth store
├── types/
│   └── api.ts                      # TypeScript interfaces & enums
└── utils/
    └── format.ts                   # Currency formatter + category icons
```

### 5.3. Module Khám phá sự kiện (Discovery)

**Trang:** `EventsPage.tsx` (`/events`)
**Auth:** Yêu cầu đăng nhập (ProtectedRoute)

**Chức năng:**
- Hiển thị danh sách sự kiện dạng card grid
- **Bộ lọc:** địa điểm, ngày (từ/đến), danh mục, trạng thái
- **Tìm kiếm:** full-text search trên title + description + location
- **Phân trang:** Pageable với page/size controls
- Mỗi card hiển thị: ảnh bìa, tiêu đề, địa điểm, ngày, giá thấp nhất, danh mục, trạng thái

**Trang chi tiết:** `EventDetailPage.tsx` (`/events/:id`)
- Hiển thị đầy đủ thông tin sự kiện + danh sách ticket tiers
- Form chọn số lượng vé cho từng tier
- Hiển thị tổng tiền theo thời gian thực
- Nút "Buy Tickets" → gọi API đặt vé

### 5.4. Module Đặt vé và Quản lý đơn hàng

**Trang đặt vé của tôi:** `MyBookingsPage.tsx` (`/my-bookings`)
**Auth:** User thường (ORGANIZER bị redirect đến dashboard)

**Chức năng:**
- Danh sách tất cả đơn đặt vé của user
- Hiển thị: mã đơn, tên sự kiện, tổng tiền, trạng thái, ngày tạo
- **Trạng thái trực quan:** Badge màu cho từng trạng thái:
  - PENDING (vàng)
  - PAID (xanh lá)
  - CANCELLED (đỏ)
  - EXPIRED (xám)
- **Hành động:** Thanh toán (nếu PENDING), Hủy đơn (nếu PENDING)
- Poll tự động kiểm tra trạng thái đơn đang xử lý

**Trang chi tiết đơn:** `BookingDetailPage.tsx` (`/bookings/:id`)
- Hiển thị đầy đủ thông tin đơn: items, giá từng vé, tổng tiền
- Trạng thái và thời gian hết hạn (nếu PENDING)

### 5.5. Module Admin Dashboard

**Layout:** `AdminLayout.tsx` với sidebar cố định bên trái
**Auth:** ADMIN only (AdminRoute guard)
**Base path:** `/admin/*`

**Sidebar Navigation:**

| Section | Item | Route | Icon |
|---|---|---|---|
| MAIN | Dashboard | `/admin/dashboard` | dashboard |
| MANAGEMENT | Manage Events | `/admin/events` | event |
| | Booking Analytics | `/admin/bookings` | shopping_cart |
| | Revenue | `/admin/revenue` | payments |
| | Manage Users | `/admin/users` | group |
| SYSTEM | Monitoring | `/admin/monitoring` | monitoring |

**Trang Tổng quan (DashboardPage.tsx):**

Gồm 3 khu vực:

**KPI Cards (4 card):**

| Card | Giá trị | Sub-value |
|---|---|---|
| Total Events | Tổng số events | Published count |
| Total Revenue | Định dạng USD | Paid bookings count |
| Total Bookings | Tổng đơn | Pending count |
| Categories | Số danh mục | Scheduled events count |

**Booking Status (2 cột):**

| Cột trái | Cột phải |
|---|---|
| Progress bars: Paid (xanh), Pending (vàng), Cancelled (đỏ), Expired (xám) — mỗi bar hiển thị count + % | Events by Category: Danh sách pill badges (VD: "Music 5", "Sports 3") |

**Top Booked Events:**
- Bảng xếp hạng 10 sự kiện có nhiều booking nhất
- Hiển thị rank (#1-#10), tên event, số booking

**Trang Booking Analytics (`/admin/bookings`):**

Sử dụng thư viện Recharts:

| Biểu đồ | Loại | Dữ liệu |
|---|---|---|
| KPI Cards | 4 card (Total, Paid, Pending bookings; Total Revenue) | Từ `/admin/dashboard/overview` |
| Booking Status Distribution | Donut Chart (PieChart innerRadius) | paid/pending/cancelled/expired |
| Daily Bookings | Bar Chart | bookingsByDay |
| Top Booked Events | Horizontal Bar Chart | topBookedEvents (top 8) |

**Trang Revenue (`/admin/revenue`):**

| Biểu đồ | Loại | Dữ liệu |
|---|---|---|
| Hero Card | Tổng doanh thu (font 36px, cyan gradient) | Từ `/admin/dashboard/revenue` |
| Revenue Trend | Line Chart | revenueByDay |
| Revenue by Event | Horizontal Bar Chart | revenueByEvent (top 10) |

**Trang Quản lý User (`/admin/users`):**

- Bảng với cột: ID, Username, Email, Role (color-coded badge), Actions (Delete)
- Responsive: cột Email ẩn trên màn hình nhỏ
- Xóa user với confirmation dialog

**Trang Giám sát (`/admin/monitoring`):**

- Danh sách 7 service với trạng thái:
  - Gateway (8888), User (8081), Event Catalog (8082), Booking (8083), Recommendation (8084), Notification (8085), Eureka (8761)
- Mỗi service hiển thị: tên, port, trạng thái (online/offline) với chấm xanh/đỏ

**Trang Quản lý sự kiện (`/admin/events`):**

Dùng chung component `AdminEventsPage.tsx` (cả Admin và Organizer).

**Chức năng:**
- **Bảng sự kiện:** Title, Location, Date, Status (badge màu), Actions (Edit, Delete)
- **Tạo/Sửa sự kiện (Modal):**
  - Form: title, description, location (AddressInput với OpenStreetMap autocomplete), event date (datetime-local), category (dropdown 10 lựa chọn), currency (dropdown 9 loại tiền tệ)
  - Upload ảnh bìa (kéo thả, preview, xóa)
  - Ticket tiers: thêm nhiều tier (tên, giá, số lượng), xóa từng tier
  - Hai nút submit: **Publish Now** (xanh lá) hoặc **Schedule Publish** (vàng — hiện thêm trường publishAt)
- **Back to Dashboard:** Link "← Back to Dashboard" ở đầu trang, context-aware (trỏ đến `/admin/dashboard` hoặc `/organizer/dashboard` tùy role)

> **Tính năng "Back to Dashboard":** Tất cả các trang con trong admin section (Bookings, Revenue, Users, Monitoring, Events) đều có link "← Back to Dashboard" ở đầu nội dung. Trên AdminLayout, link này hiển thị khi path ≠ `/admin/dashboard`.

### 5.6. Module Organizer Dashboard

**Layout:** `OrganizerLayout.tsx` với sidebar riêng
**Auth:** ORGANIZER only (OrganizerRoute guard)
**Base path:** `/organizer/*`

**Sidebar Navigation:**

| Section | Item | Route | Icon |
|---|---|---|---|
| MAIN | Dashboard | `/organizer/dashboard` | dashboard |
| MANAGEMENT | Manage Events | `/organizer/events` | event |
| | Attendees | `/organizer/attendees` | group |
| ANALYTICS | Statistics | `/organizer/statistics` | bar_chart |

**Trang Tổng quan (OrganizerDashboardPage.tsx):**

| Khu vực | Nội dung |
|---|---|
| **KPI Cards (4 card)** | Total Events (published count), Published Events (scheduled count), Drafts (cancelled count), Categories (total events) |
| **Recent Events Table** | Cột: Event Name (kèm ảnh), Location, Date, Status (badge màu). Tối đa 10 events gần nhất. |
| **Empty State** | Nếu chưa có event: icon + "You haven't created any events yet" + nút "Create your first event" → chuyển đến Manage Events |

**Trang Người đặt vé (OrganizerAttendeesPage.tsx):**

Cho phép nhà tổ chức xem chi tiết những ai đã đặt vé cho từng sự kiện và xuất dữ liệu ra Excel.

| Khu vực | Nội dung |
|---|---|
| **Event Selector** | Dropdown chọn sự kiện (tự động chọn event đầu tiên). Danh sách event được auto-scope theo organizer (backend filter). |
| **Summary Cards (4 card)** | Total Bookings, Paid Bookings, Pending Bookings, Total Revenue (chỉ tính PAID) — tính toán client-side từ danh sách attendees |
| **Attendee Table** | Cột: Booking #, Attendee (username), Email, Tickets (VD: "Tier#3 x2"), Amount ($), Status (badge màu), Booked At (date) |
| **Export Button** | Nút "Export Excel" (xanh lá) — gọi API `/organizer/events/{id}/attendees/export`, nhận blob `.xlsx` và trigger download qua trình duyệt |
| **Empty State** | Nếu sự kiện chưa có ai đặt: icon group_off + thông báo |

**Trang Thống kê (OrganizerStatisticsPage.tsx):**

Trang phân tích chuyên sâu với biểu đồ tương tác, hiển thị số liệu đặt vé tổng hợp trên tất cả sự kiện của organizer.

| Khu vực | Nội dung |
|---|---|
| **KPI Cards (4 card)** | Total Bookings, Total Revenue ($), Paid Bookings, Pending Bookings — dữ liệu từ `/organizer/statistics` |
| **Booking Status (Pie Chart)** | Donut chart phân phối trạng thái: Paid (xanh), Pending (vàng), Cancelled (đỏ), Expired (xám) |
| **Daily Bookings (Bar Chart)** | Cột bookings theo ngày — trục X: date, trục Y: count |
| **Top Booked Events (Horizontal Bar)** | Top 10 sự kiện có nhiều booking nhất của organizer |
| **Revenue by Event (Horizontal Bar)** | Top 10 sự kiện có doanh thu cao nhất |

### 5.7. Module Xác thực và Hồ sơ

**Trang Đăng nhập (`/login`):**
- Form: email + password
- "Remember me" checkbox
- Link "Forgot password?", "Don't have an account? Register here"
- Xử lý lỗi: thông báo lỗi từ API

**Trang Đăng ký (`/register`):**
- Form: username + email + password
- Link "Already have an account? Log in here"

**Trang Xác thực email (`/verify-email`):**
- Nhập mã OTP 6 chữ số
- Gọi API verify-email

**Trang Hồ sơ (`/profile`):**
- Hiển thị: username, email, role, avatar
- Form cập nhật email + upload avatar mới

**Trang Đổi mật khẩu (`/change-password`):**
- Form: old password + new password

### 5.8. Đa ngôn ngữ (i18n)

- **Thư viện:** `i18next` + `react-i18next` + `i18next-browser-languagedetector`
- **Ngôn ngữ hỗ trợ:** Tiếng Anh (`en`), Tiếng Việt (`vi`)
- **Detection order:** `localStorage` → `navigator.language`
- **File translations:** `src/i18n/locales/en.json` và `vi.json`
- **Sử dụng trong code:** `const { t } = useTranslation(); t('dashboard.totalEvents')`
- **Language Switcher:** Component `LanguageSwitcher.tsx` (góc trái dưới màn hình, ẩn trên auth pages)

**Phạm vi dịch:** Toàn bộ UI text bao gồm:
- Navigation (Discovery, My Bookings, Manage Events, Dashboard, Attendees, Statistics, ...)
- Auth (Login, Register, Verify Email, Change Password)
- Events (categories, statuses, form labels)
- Bookings (statuses, actions)
- Dashboard (KPIs, charts, analytics)
- Organizer (attendees table, statistics, export)
- Users (roles, management)
- Common (buttons, messages, confirmations)

### 5.9. Cơ chế phân quyền Client-side

Hệ thống sử dụng **4 Route Guards** để bảo vệ client-side routing:

| Guard | Điều kiện | Redirect nếu fail |
|---|---|---|
| `ProtectedRoute` | `isAuthenticated === true` | `/login` |
| `AdminRoute` | `isAuthenticated && role === 'ADMIN'` | `/events` |
| `OrganizerRoute` | `isAuthenticated && role === 'ORGANIZER'` | `/events` |
| `EventManagerRoute` | `isAuthenticated && (role === 'ADMIN' \|\| role === 'ORGANIZER')` | `/events` |

**Auth Store (Zustand):**

```typescript
interface AuthState {
  user: AuthResponse | null;    // { id, username, role, email }
  token: string | null;         // JWT access token
  isAuthenticated: boolean;     // !!localStorage.getItem('accessToken')
  login: (user, token) => void; // Lưu vào localStorage + Zustand state
  logout: () => void;           // Xóa localStorage + Zustand state
}
```

- Persistence: `accessToken` và `user` được lưu trong `localStorage`
- Khi app khởi động, Zustand rehydrate state từ localStorage
- Axios interceptor tự động gắn `Authorization: Bearer <token>` vào mọi request
- Khi nhận HTTP 401 → tự động xóa auth → redirect `/login`

**Header Navigation (theo role):**

| Vai trò | Links hiển thị |
|---|---|
| USER (thường) | Discovery + My Bookings |
| ORGANIZER | Discovery + Dashboard (`/organizer/dashboard`) |
| ADMIN | Discovery + Dashboard (`/admin/dashboard`) |

**Bảng phân quyền đầy đủ:**

| Route | USER | ORGANIZER | ADMIN | Không đăng nhập |
|---|---|---|---|---|
| `/login`, `/register`, `/verify-email` | | | | ✓ |
| `/` | Redirect → `/events` | | | |
| `/events`, `/events/:id` | ✓ | ✓ | ✓ | |
| `/my-bookings` | ✓ | Redirect → `/organizer/dashboard` | | |
| `/bookings/:id` | ✓ | ✓ | ✓ | |
| `/profile`, `/change-password` | ✓ | ✓ | ✓ | |
| `/admin/events` | | ✓ | ✓ | |
| `/admin/dashboard`, `/admin/bookings`, `/admin/revenue`, `/admin/users`, `/admin/monitoring` | | | ✓ | |
| `/organizer/dashboard`, `/organizer/events` | | ✓ | | |
| `/organizer/attendees`, `/organizer/statistics` | | ✓ | | |

---

## Phụ lục: Danh sách công nghệ

| Danh mục | Công nghệ | Phiên bản |
|---|---|---|
| **Backend Runtime** | Java | 17 |
| **Backend Framework** | Spring Boot | 3.2.5 |
| **Microservices** | Spring Cloud | 2023.0.2 |
| **API Gateway** | Spring Cloud Gateway | — |
| **Service Discovery** | Netflix Eureka | — |
| **Database** | PostgreSQL | 15+ |
| **Cache & Lock** | Redis / Redisson | 7-alpine / 3.27.2 |
| **Message Broker** | Apache Kafka (Confluent) | 7.7.1 |
| **ORM** | Hibernate / Spring Data JPA | 6.4 |
| **Auth** | jjwt (JWT) | 0.12.3 |
| **Object Mapping** | MapStruct | 1.5.5 |
| **Excel Export** | Apache POI (poi-ooxml) | 5.2.5 |
| **API Docs** | Springdoc OpenAPI | 2.3.0 |
| **Resilience** | Resilience4j | 2.2.0 |
| **Monitoring** | Micrometer + Prometheus | — |
| **Build** | Apache Maven (Wrapper) | — |
| **Container** | Docker + Docker Compose | — |
| **Frontend UI** | React + TypeScript | 19 / 6.0 |
| **Build Tool** | Vite | 8.0 |
| **Routing** | React Router DOM | 7.6 |
| **State** | Zustand | 5.0 |
| **HTTP** | Axios | 1.9 |
| **CSS** | Tailwind CSS | 3.4 |
| **Charts** | Recharts | 3.8 |
| **i18n** | i18next | 26.0 |
| **Lint** | ESLint | 10.2 |

---

*Tài liệu được tổng hợp từ mã nguồn, cấu hình hệ thống, và các cuộc hội thoại phát triển. Phiên bản: 2026-05.*
