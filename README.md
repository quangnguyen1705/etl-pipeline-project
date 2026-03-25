# 📊 ETL Pipeline Project (Spring Boot & Quartz)
**Author:** Dang-Quang (Frederick) Nguyen
**Date:** March 24th, 2026

## 📌 Mổ tả (Description)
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
- Framework: (React / Vue / Angular tùy Quang chọn nhé).
- Libraries: Axios (API), React-JS-Cron (Giao diện đặt lịch).