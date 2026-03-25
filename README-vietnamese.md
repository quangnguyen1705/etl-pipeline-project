# 📊 ETL Pipeline Project (Spring Boot & Quartz)
**Author:** Dang-Quang (Frederick) Nguyen.

**Date:** March 24th, 2026

## 📌 Mô tả (Description)
Dự án ETL (Extract, Transform, Load) cho phép người dùng tự cấu hình nguồn dữ liệu, ánh xạ cột và đặt lịch trình tự động đổ dữ liệu vào MySQL.

## 🚀 Tính năng chính
- Dynamic Data Source: Hỗ trợ lấy dữ liệu từ nhiều nguồn: Excel, PostgreSQL, SQL Server.
- Schema Mapping: Cho phép người dùng chọn các cột cụ thể từ nguồn và ánh xạ sang bảng đích trong MySQL.
- Dynamic Table Creation: Tự động tạo bảng trong MySQL dựa trên cấu hình metadata từ Frontend.
- Job Scheduling (Quartz): Đặt lịch chạy tự động theo thời gian tùy chỉnh (Cron Expression).
- Job Management: Giao diện quản lý trạng thái, lịch sử chạy và tạm dừng/tiếp tục các tác vụ ETL.

## 🛠 Công nghệ sử dụng
Backend (Spring Boot)
- Java 17 / Spring Boot 3.x
- Spring Data JDBC/JPA: Quản lý Database.
- Quartz Scheduler: Trái tim điều khiển lịch trình công việc.
- Apache POI: Xử lý đọc file Excel.
- MySQL Connector: Kết nối cơ sở dữ liệu đích.

Frontend
- Framework: React.
- Libraries: Axios (API), React-JS-Cron (Giao diện đặt lịch).

## 🏗 Kiến trúc hệ thống
Hệ thống hoạt động theo luồng:
- Frontend: Người dùng cấu hình kết nối nguồn -> Chọn cột -> Đặt lịch (Cron).
- Backend (API): Nhận JSON, tạo bảng đích trong MySQL nếu chưa có.
- Quartz: Đăng ký một JobDetail và Trigger vào MySQL (bảng QRTZ_).
- Execution: Đến giờ hẹn, DynamicETLJob sẽ thực thi: kết nối nguồn, lấy dữ liệu và BATCH INSERT vào MySQL.

## 🏗️ Cấu trúc thư mục tổng thể.

```text
etl-pipeline-project/
├── backend/                # Spring Boot App
├── frontend/               # React App (Vite)
└── README.md               # File hướng dẫn chung (đã soạn ở bước trước)
```

# 📂 ETL Pipeline Project Structure
```text
etl-pipeline-project/
├── backend/                             # Spring Boot Application (Java)
│   ├── src/main/java/com/quang/etl/
│   │   ├── config/                      # Cấu hình hệ thống (Quartz, CORS, DB)
│   │   ├── controller/                  # REST API Endpoints (Pipeline, Jobs)
│   │   ├── service/                     # Business Logic (ETL, Scheduler)
│   │   ├── job/                         # Quartz Job Execution (Worker logic)
│   │   ├── model/                       # Data Models (DTO, Entity)
│   │   ├── repository/                  # Spring Data JPA (MySQL)
│   │   └── util/                        # Helpers (SqlGenerator, TypeMapper)
│   ├── src/main/resources/
│   │   ├── schema-quartz.sql            # Script khởi tạo bảng Quartz
│   │   └── application.yml              # Cấu hình hệ thống
│   └── pom.xml                          # Dependencies Maven
├── frontend/                            # React Application (Vite)
│   ├── src/
│   │   ├── api/                         # Cấu hình Axios & API calls
│   │   ├── components/                  # UI Components tái sử dụng
│   │   ├── features/                    # Modules: Connection, Mapping, Scheduler
│   │   ├── hooks/                       # Custom React Hooks
│   │   ├── pages/                       # Pages: Dashboard, Create Pipeline
│   │   ├── store/                       # State Management (Zustand/Redux)
│   │   ├── utils/                       # Helpers (Cron parser, Formatter)
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── index.html
│   ├── vite.config.js
│   └── package.json                     # Dependencies NPM
└── README.md                            # Tài liệu hướng dẫn dự án
```
## 📝 Hướng dẫn cài đặt
1. Database Setup

Tạo database MySQL và chạy các script để khởi tạo bảng cho Quartz:

``` 
CREATE DATABASE etl_pipeline;
-- Chạy script quartz.sql (tìm thấy trong thư viện quartz-scheduler)

```
2. Cấu hình Backend (application.properties)
```
spring.datasource.url=jdbc:mysql://localhost:3306/etl_pipeline
spring.datasource.username=root
spring.datasource.password=your_password

# Quartz Properties
spring.quartz.job-store-type=jdbc
spring.quartz.jdbc.initialize-schema=always
```
3. Khởi chạy
- Backend: Chạy lệnh ./mvnw spring-boot:run
- Frontend: Chạy lệnh npm install và npm start
