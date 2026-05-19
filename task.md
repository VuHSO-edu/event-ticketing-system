# Admin Dashboard Description

## Overview

Admin Dashboard là trung tâm quản trị của hệ thống Event Ticketing System, cho phép ADMIN theo dõi, quản lý và kiểm soát toàn bộ hoạt động của nền tảng theo thời gian thực.

Dashboard được thiết kế để:
- Quản lý event
- Kiểm duyệt nội dung
- Theo dõi booking
- Phân tích doanh thu
- Quản lý người dùng
- Theo dõi recommendation system
- Giám sát hệ thống realtime

Dashboard đóng vai trò là “Control Center” của toàn bộ hệ thống microservice.

---

# Main Objectives

Dashboard giúp ADMIN:

- Quản lý toàn bộ event trong hệ thống
- Duyệt và kiểm duyệt event
- Theo dõi doanh thu và lượng booking
- Giám sát hiệu suất hệ thống
- Theo dõi hành vi người dùng
- Phân tích xu hướng sự kiện
- Kiểm soát recommendation system
- Theo dõi trạng thái Kafka và notification

---

# Dashboard Features

## 1. Overview Dashboard

Trang tổng quan hiển thị nhanh các thông tin quan trọng nhất của hệ thống.

Bao gồm:
- Tổng số event
- Event đang hoạt động
- Event chờ duyệt
- Tổng booking
- Tổng doanh thu
- Số lượng user
- Số lượng organizer
- Event bị ẩn
- Thống kê realtime

Dashboard overview giúp ADMIN nắm được tình trạng toàn hệ thống chỉ trong một màn hình.

---

## 2. Event Management Dashboard

Module này cho phép ADMIN quản lý toàn bộ event.

ADMIN có thể:
- Xem danh sách event
- Duyệt event
- Từ chối event
- Ẩn event vi phạm
- Xóa event
- Hẹn giờ publish
- Chỉnh sửa thông tin event

Thông tin event hiển thị:
- Tên event
- Organizer
- Category
- Giá vé
- Currency
- Trạng thái
- Thời gian tạo
- Thời gian publish

Dashboard hỗ trợ:
- filter
- search
- pagination
- sorting

để xử lý số lượng event lớn.

---

## 3. Booking Analytics Dashboard

Module này giúp ADMIN theo dõi hoạt động booking của hệ thống.

Bao gồm:
- Tổng booking
- Booking thành công
- Booking thất bại
- Tỉ lệ booking
- Event bán chạy nhất
- Booking theo thời gian
- Booking theo category

Dashboard giúp:
- phân tích hành vi người dùng
- phát hiện spike traffic
- theo dõi concurrent booking

đặc biệt hữu ích cho các sự kiện lớn.

---

## 4. Revenue Dashboard

Dashboard doanh thu giúp ADMIN theo dõi:
- Tổng doanh thu hệ thống
- Doanh thu theo event
- Doanh thu theo organizer
- Doanh thu theo category
- Doanh thu theo tiền tệ

Hệ thống hỗ trợ:
- multi-currency
- thống kê doanh thu theo VND/USD/EUR
- biểu đồ doanh thu realtime

Module này hỗ trợ:
- business analytics
- financial reporting
- organizer performance tracking

---

## 5. User Management Dashboard

Cho phép ADMIN quản lý user trong hệ thống.

Bao gồm:
- Danh sách user
- Danh sách organizer
- Trạng thái tài khoản
- Vai trò user

ADMIN có thể:
- khóa tài khoản
- mở khóa tài khoản
- thay đổi role
- quản lý organizer

Dashboard cũng hỗ trợ:
- tìm kiếm user
- filter theo role
- xem lịch sử hoạt động

---

## 6. Moderation Dashboard

Đây là module kiểm duyệt nội dung.

ADMIN có thể:
- xem event bị report
- xem event spam
- ẩn event vi phạm
- reject event
- xóa nội dung không phù hợp

Module này giúp:
- đảm bảo chất lượng nền tảng
- chống spam
- kiểm soát nội dung độc hại

---

## 7. Recommendation Analytics Dashboard

Dashboard này hỗ trợ phân tích recommendation system.

Hệ thống hiển thị:
- category phổ biến
- event được recommend nhiều nhất
- tỉ lệ click recommendation
- hành vi người dùng
- xu hướng booking

Module này giúp:
- cải thiện recommendation algorithm
- phân tích sở thích user
- tối ưu content-based filtering

---

## 8. Real-time Monitoring Dashboard

Dashboard realtime dùng để giám sát hệ thống microservice.

Bao gồm:
- Online users
- Active booking requests
- Kafka queue
- Notification queue
- API response time
- Error rate
- Service health

Module này hỗ trợ:
- monitoring
- troubleshooting
- performance analysis

---

# Dashboard Architecture

Dashboard hoạt động theo mô hình microservice:

Frontend Dashboard
→ Gateway Service
→ Business Services

Bao gồm:
- event_catalog_service
- booking_service
- user_service
- recommendation_service
- notification_service

Gateway chịu trách nhiệm:
- authentication
- authorization
- routing request

---

# Security

Dashboard chỉ cho phép:

ROLE_ADMIN

truy cập.

Hệ thống sử dụng:
- JWT authentication
- Gateway validation
- Role-based authorization

để bảo vệ toàn bộ dashboard APIs.

---

# Frontend Design

Dashboard được thiết kế theo phong cách:
- hiện đại
- realtime
- responsive
- dễ mở rộng

Frontend sử dụng:
- React 19
- TypeScript
- TailwindCSS
- Chart.js / Recharts

Dashboard layout gồm:
- Sidebar navigation
- Topbar statistics
- Realtime charts
- Data tables
- Analytics widgets

---

# Benefits

Admin Dashboard giúp hệ thống:
- quản lý tập trung
- theo dõi realtime
- mở rộng dễ dàng
- hỗ trợ analytics
- cải thiện recommendation
- tăng khả năng kiểm soát nền tảng

Đây là thành phần quan trọng để hệ thống Event Ticketing có thể hoạt động ở quy mô lớn và hỗ trợ nhiều organizer cùng lúc.