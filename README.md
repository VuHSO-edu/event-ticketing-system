# 🎟️ Event Ticketing System

> **Hệ thống đặt vé sự kiện trực tuyến** xây dựng theo kiến trúc **Microservices** với Spring Boot & Spring Cloud.
> Hỗ trợ xác thực JWT, phân quyền theo vai trò, đặt vé theo thời gian thực với cơ chế chống bán vượt quá số lượng.

---

## 📋 Mục lục

- [Tổng quan kiến trúc](#-tổng-quan-kiến-trúc)
- [Công nghệ sử dụng](#-công-nghệ-sử-dụng)
- [Cấu trúc dự án](#-cấu-trúc-dự-án)
- [Yêu cầu hệ thống](#-yêu-cầu-hệ-thống)
- [Cài đặt & Chạy dự án](#-cài-đặt--chạy-dự-án)
  - [Chạy với Docker (Khuyến nghị)](#1-chạy-với-docker-khuyến-nghị)
  - [Chạy từng service thủ công](#2-chạy-từng-service-thủ-công)
- [Biến môi trường](#-biến-môi-trường)
- [API Reference](#-api-reference)
- [Luồng hoạt động](#-luồng-hoạt-động)
- [Swagger UI](#-swagger-ui)

---

## 🏗️ Tổng quan kiến trúc

Hệ thống gồm **5 microservices** độc lập, giao tiếp nội bộ qua **Eureka Service Discovery**:

```
                         ┌─────────────────────┐
                         │   Eureka Server      │
                         │   (Port: 8761)       │
                         └──────────┬──────────┘
                                    │  Service Registry
          ┌─────────────────────────┼─────────────────────────┐
          │                         │                         │
┌─────────▼─────────┐  ┌────────────▼───────────┐  ┌─────────▼─────────┐
│   User Service    │  │  Event Catalog Service  │  │  Booking Service   │
│   (Port: 8080)    │  │      (Port: 8081)       │  │    (Port: 8082)    │
│                  │  │                        │  │                    │
│ • Auth (JWT)     │  │ • Quản lý sự kiện       │  │ • Đặt vé           │
│ • User Profile   │  │ • Ticket Tiers          │  │ • Lịch sử đặt vé   │
│ • Admin Mgmt     │  │                        │  │ • Pessimistic Lock  │
└─────────┬─────────┘  └────────────┬───────────┘  └─────────┬─────────┘
          │                        │                         │
          └────────────────────────┼─────────────────────────┘
                                   │
              ┌────────────────────┼────────────────────┐
              │                    │                    │
   ┌──────────▼──────────┐  ┌───────▼───────────┐  ┌──────▼───────────┐
   │   Gateway Service   │  │  PostgreSQL DB    │  │  Frontend (Vue)   │
   │   (Port: 8083)      │  │  (Port: 5432)     │  │  (Port: 5173)    │
   │                     │  │  Database: ets    │  │                  │
   │ • JWT Auth Filter   │  └───────────────────┘  └──────────────────┘
   │ • Route Dispatcher  │
   │ • Role-based Auth   │
   └────────────────────┘
```

---

## 🛠️ Công nghệ sử dụng

| Thành phần          | Công nghệ                                    |
|---------------------|----------------------------------------------|
| Language            | Java 17                                      |
| Framework           | Spring Boot 3.2.5                           |
| Service Discovery   | Spring Cloud Netflix Eureka 2023.0.2        |
| API Gateway         | Spring Cloud Gateway                         |
| Database            | PostgreSQL 15+                               |
| ORM                 | Spring Data JPA / Hibernate 6.4             |
| API Docs            | SpringDoc OpenAPI (Swagger UI) 2.3.0         |
| Frontend            | Vue.js 3 + Vite                              |
| Build Tool          | Apache Maven                                 |
| Containerization    | Docker & Docker Compose                      |
| Utilities           | Lombok, MapStruct, Spring Validation         |
| Security            | JWT (Access Token + Refresh Token)           |

---

## 📁 Cấu trúc dự án

```
event_ticketing_system/
│
├── docker-compose.yml              # Orchestration cho Database + Eureka
│
├── pom.xml                         # Parent POM (Multi-module Maven)
│
├── sql/                            # Database scripts
│   └── fake_data.sql              # Dữ liệu mẫu
│
├── database_server/               # PostgreSQL container config
│   ├── Dockerfile
│   └── .env
│
├── eureka_service/                # Service Discovery (port 8761)
│   ├── Dockerfile
│   ├── .env
│   └── src/
│
├── gateway_service/                # API Gateway (port 8083)
│   ├── pom.xml
│   └── src/main/java/.../
│       ├── config/                # Route configuration
│       ├── filter/                # JWT Auth Filter
│       └── security/              # Security config
│
├── user_service/                  # Xác thực & quản lý người dùng (port 8080)
│   ├── pom.xml
│   └── src/main/java/.../
│       ├── controller/             # AuthController, UserController, AdminController
│       ├── service/
│       ├── repository/
│       ├── dto/
│       ├── entity/
│       └── util/
│
├── event_catalog_service/          # Quản lý sự kiện & ticket tiers (port 8081)
│   ├── pom.xml
│   └── src/main/java/.../
│       ├── controller/            # EventController, FileController
│       ├── service/
│       ├── repository/
│       ├── dto/
│       ├── entity/
│       └── util/
│
├── booking_service/               # Đặt vé & lịch sử (port 8082)
│   ├── pom.xml
│   └── src/main/java/.../
│       ├── controller/            # BookingController
│       ├── service/
│       ├── repository/
│       ├── dto/
│       ├── entity/
│       └── util/
│
├── library/                       # Shared libraries
│   ├── vuhso-common/              # Common utilities, exceptions, constants
│   │   ├── pom.xml
│   │   └── src/main/java/.../
│   └── vuhso-data/               # Shared data layer (entities, repositories)
│       ├── pom.xml
│       └── src/main/java/.../
│
└── frontend/                     # Vue.js frontend application
    └── event_ticket/              # Main frontend project
        ├── package.json
        ├── vite.config.js
        └── src/
            ├── components/
            ├── views/
            ├── router/
            ├── stores/
            └── assets/
```

---

## 💻 Yêu cầu hệ thống

| Công cụ           | Phiên bản tối thiểu |
|-------------------|---------------------|
| Java JDK         | 17+                 |
| Apache Maven     | 3.8+                |
| Node.js          | 18+ (cho frontend) |
| Docker           | 20.10+              |
| Docker Compose   | 2.0+                |
| PostgreSQL       | 15+ *(nếu chạy local)* |

---

## 🚀 Cài đặt & Chạy dự án

### 1. Chạy với Docker (Khuyến nghị)

Cách dễ nhất để khởi động infrastructure (Database + Eureka) là dùng Docker Compose.

**Bước 1:** Clone repository

```bash
git clone https://gitlab.com/VuHSO-edu/event-ticket-system.git
cd event_ticketing_system
```

**Bước 2:** Kiểm tra & tùy chỉnh file `.env` (nếu cần)

```bash
# database_server/.env
POSTGRESQL_DATABASE=ets
POSTGRESQL_USER=admin
POSTGRESQL_PASSWORD=admin123
POSTGRESQL_PORT=5432

# eureka_service/.env
EUREKA_SERVER_PORT=8761
EUREKA_HOSTNAME=eureka_service
```

**Bước 3:** Khởi động Database và Eureka Server

```bash
docker compose up -d
```

> ✅ Lệnh này sẽ khởi động:
> - `ets_database` – PostgreSQL server trên port `5432`
> - `ets_eureka` – Eureka Dashboard trên port `8761`

**Bước 4:** Kiểm tra trạng thái các container

```bash
docker compose ps
docker compose logs -f
```

**Bước 5:** Chạy từng microservice (xem phần dưới)

---

### 2. Chạy từng service thủ công

Sau khi Docker đã khởi động Database và Eureka, chạy từng service theo **đúng thứ tự** sau:

#### ① Eureka Service (Service Discovery)

> **Ưu tiên cao nhất** — Các service khác sẽ đăng ký vào đây.
> Nếu đã dùng Docker Compose ở Bước 3, bỏ qua bước này.

```bash
cd eureka_service
./mvnw spring-boot:run
```

Kiểm tra: [http://localhost:8761](http://localhost:8761)

---

#### ② Gateway Service (API Gateway)

```bash
cd gateway_service
./mvnw spring-boot:run
```

Service khởi động tại: `http://localhost:8083`

> Đây là điểm vào duy nhất cho tất cả các microservice. JWT Authentication được xử lý tại đây.

---

#### ③ User Service (Authentication & User Management)

```bash
cd user_service
./mvnw spring-boot:run
```

Service khởi động tại: `http://localhost:8080`

---

#### ④ Event Catalog Service (Event & Ticket Tier Management)

```bash
cd event_catalog_service
./mvnw spring-boot:run
```

Service khởi động tại: `http://localhost:8081`

---

#### ⑤ Booking Service (Ticket Booking)

```bash
cd booking_service
./mvnw spring-boot:run
```

Service khởi động tại: `http://localhost:8082`

---

#### ⑥ Frontend (Vue.js)

```bash
cd frontend/event_ticket
npm install
npm run dev
```

Frontend khởi động tại: `http://localhost:5173`

---

#### ▶️ Build JAR và chạy (Production)

```bash
# Build tất cả services
cd eureka_service && ./mvnw clean package -DskipTests
cd ../gateway_service && ./mvnw clean package -DskipTests
cd ../user_service && ./mvnw clean package -DskipTests
cd ../event_catalog_service && ./mvnw clean package -DskipTests
cd ../booking_service && ./mvnw clean package -DskipTests

# Chạy JAR
java -jar eureka_service/target/eureka_service-0.0.1-SNAPSHOT.jar
java -jar gateway_service/target/gateway_service-0.0.1-SNAPSHOT.jar
java -jar user_service/target/user_service-0.0.1-SNAPSHOT.jar
java -jar event_catalog_service/target/event_catalog_service-0.0.1-SNAPSHOT.jar
java -jar booking_service/target/booking_service-0.0.1-SNAPSHOT.jar
```

---

## 🔐 Biến môi trường

Cấu hình mặc định của mỗi service (trong `application.yaml`):

| Service               | Biến                  | Mặc định              |
|-----------------------|-----------------------|-----------------------|
| **Database**          | `POSTGRESQL_DATABASE` | `ets`                 |
|                       | `POSTGRESQL_USER`     | `admin`               |
|                       | `POSTGRESQL_PASSWORD` | `admin123`            |
|                       | `POSTGRESQL_PORT`     | `5432`                |
| **Eureka**            | `EUREKA_SERVER_PORT`  | `8761`                |
|                       | `EUREKA_HOSTNAME`     | `eureka_service`      |
| **Gateway**           | `JWT_SECRET`          | *(xem application.yaml)* |
|                       | `JWT_ACCESS_TTL`      | `900000` ms (15 phút) |
|                       | `JWT_REFRESH_TTL`     | `86400000` ms (24 giờ) |
| **User Service**      | Server Port           | `8080`                |
| **Event Catalog**     | Server Port           | `8081`                |
| **Booking Service**   | Server Port           | `8082`                |
| **Gateway Service**   | Server Port           | `8083`                |

> ⚠️ **Lưu ý bảo mật:** Thay đổi `jwt.secret` và mật khẩu database trước khi deploy lên môi trường production.

---

## 📡 API Reference

> **Lưu ý:** Tất cả các request nên được gửi qua **Gateway Service** tại `http://localhost:8083`

### 🔑 User Service — Auth API (`/api/v1/auth`)

| Method | Endpoint              | Mô tả                    | Auth yêu cầu |
|--------|-----------------------|--------------------------|--------------|
| `POST` | `/api/v1/auth/register` | Đăng ký tài khoản mới   | ❌ Không      |
| `POST` | `/api/v1/auth/login`    | Đăng nhập, nhận JWT      | ❌ Không      |
| `POST` | `/api/v1/auth/refresh`   | Làm mới Access Token     | ❌ Không      |

**Ví dụ — Đăng ký:**
```json
POST /api/v1/auth/register
{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "SecurePass123!"
}
```

**Ví dụ — Đăng nhập:**
```json
POST /api/v1/auth/login
{
  "email": "john@example.com",
  "password": "SecurePass123!"
}
```

---

### 👤 User Service — User API (`/api/v1/users`)

| Method  | Endpoint                    | Mô tả                     | Auth yêu cầu |
|---------|-----------------------------|---------------------------|--------------|
| `GET`   | `/api/v1/users/get-profile`   | Xem hồ sơ cá nhân         | ✅ JWT        |
| `PUT`   | `/api/v1/users/update-profile`| Cập nhật thông tin cá nhân | ✅ JWT        |

---

### 🛡️ User Service — Admin API (`/api/v1/admin`)

| Method   | Endpoint                          | Mô tả                    | Auth yêu cầu  |
|----------|-----------------------------------|--------------------------|---------------|
| `GET`    | `/api/v1/admin/get-all-users`      | Lấy danh sách người dùng | ✅ Admin role  |
| `GET`    | `/api/v1/admin/get-user-by-id?id=` | Lấy thông tin theo ID    | ✅ Admin role  |
| `DELETE` | `/api/v1/admin/delete-user-by-id?id=` | Xóa người dùng       | ✅ Admin role  |

---

### 🎪 Event Catalog Service — Event API (`/api/events`)

| Method | Endpoint                 | Mô tả                                        | Auth yêu cầu      |
|--------|--------------------------|----------------------------------------------|-------------------|
| `GET`  | `/api/events`            | Lấy danh sách sự kiện (phân trang + lọc)     | ❌ Không          |
| `GET`  | `/api/events/{id}`       | Xem chi tiết sự kiện + tất cả ticket tiers    | ❌ Không          |
| `POST` | `/api/events`            | Tạo sự kiện mới                             | ✅ Admin/Organizer |
| `POST` | `/api/events/{id}/tiers` | Thêm ticket tiers cho sự kiện               | ✅ Admin           |

**Query Parameters cho `GET /api/events`:**
| Param      | Kiểu     | Mô tả                                                    | Mặc định |
|------------|----------|----------------------------------------------------------|----------|
| `location` | `string` | Lọc theo địa điểm (không phân biệt hoa/thường)          | -        |
| `dateFrom` | `string` | Lọc từ ngày (ISO 8601: `2025-01-01T00:00:00`)           | -        |
| `dateTo`   | `string` | Lọc đến ngày (ISO 8601: `2026-12-31T23:59:59`)          | -        |
| `page`     | `int`    | Số trang (bắt đầu từ 0)                                 | `0`      |
| `size`     | `int`    | Số item mỗi trang                                       | `10`     |

**Ví dụ — Lọc sự kiện tại Hà Nội:**
```
GET /api/events?location=Hanoi&page=0&size=10
```

---

### 🎫 Booking Service — Booking API (`/api/bookings`)

| Method | Endpoint                   | Mô tả                                      | Auth yêu cầu |
|--------|----------------------------|--------------------------------------------|--------------|
| `POST` | `/api/bookings`            | Tạo đặt vé mới (trạng thái: `PENDING`)     | ✅ JWT        |
| `GET`  | `/api/bookings/{id}`       | Xem chi tiết đơn đặt vé theo ID            | ✅ JWT        |
| `GET`  | `/api/bookings/my-bookings` | Xem lịch sử đặt vé của bản thân          | ✅ JWT        |

**Ví dụ — Tạo đặt vé:**
```json
POST /api/bookings
Authorization: Bearer <token>

{
  "items": [
    { "ticketTierId": 1, "quantity": 2 },
    { "ticketTierId": 3, "quantity": 1 }
  ]
}
```

> 🔒 **Tính năng chống bán quá vé (Overselling Prevention):** Booking Service sử dụng **Pessimistic Locking** trên database để đảm bảo tính nhất quán khi nhiều người đặt cùng lúc. Đơn hàng sẽ hết hạn sau **10 phút** nếu chưa thanh toán.

---

## 🔄 Luồng hoạt động

### Luồng đặt vé cơ bản

```
1. Người dùng đăng ký / đăng nhập
   POST /api/v1/auth/register hoặc /login
   → Nhận Access Token (JWT)

2. Xem danh sách sự kiện
   GET /api/events?location=Hanoi
   → Chọn sự kiện và ticket tier phù hợp

3. Tạo đơn đặt vé
   POST /api/bookings
   Authorization: Bearer <token>
   → Đơn ở trạng thái PENDING (hết hạn sau 10 phút)

4. Thanh toán (đang phát triển)

5. Xem lịch sử đặt vé
   GET /api/bookings/my-bookings
```

---

## 📑 Swagger UI

Interactive API documentation được tích hợp sẵn cho:

| Service               | Swagger UI URL                                |
|-----------------------|-----------------------------------------------|
| User Service          | http://localhost:8080/swagger-ui.html         |
| Event Catalog Service | http://localhost:8081/swagger-ui.html         |
| Booking Service       | http://localhost:8082/swagger-ui.html         |
| API Docs (JSON)       | http://localhost:8081/api-docs                |
| API Docs (JSON)       | http://localhost:8082/api-docs                |
| Eureka Dashboard      | http://localhost:8761                         |
| Gateway Health        | http://localhost:8083/actuator/health         |

---

## 🗺️ Lộ trình phát triển (Roadmap)

- [x] User Service — Đăng ký, đăng nhập, JWT Authentication
- [x] Event Catalog Service — CRUD sự kiện & ticket tiers
- [x] Booking Service — Đặt vé với Pessimistic Locking
- [x] Eureka Service Discovery
- [x] Gateway Service — JWT Auth Filter & Route Dispatcher
- [x] Common Library — Shared utilities & data layer
- [ ] Payment Service — Tích hợp thanh toán
- [ ] Notification Service — Email/SMS xác nhận đặt vé
- [ ] CI/CD Pipeline — GitLab CI

---

## 👨‍💻 Tác giả

**VuHSO** — [GitLab Profile](https://gitlab.com/VuHSO-edu)

---

## 📄 License

Dự án được phát triển cho mục đích học tập và nghiên cứu.