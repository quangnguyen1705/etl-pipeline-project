## 📊 ETL Pipeline Project (Spring Boot & React)

A professional ETL (Extract, Transform, Load) system that allows users to dynamically configure data sources, map columns, and schedule automated data synchronization into MySQL.

## 🚀 Key Features
- Dynamic Data Source: Supports fetching data from multiple sources: Excel files, PostgreSQL, and SQL Server.
- Schema Mapping: Interface for users to select specific source columns and map them to target tables in MySQL.
- Dynamic Table Creation: Automatically generates MySQL tables based on the metadata configuration sent from the Frontend.
- Job Scheduling (Quartz): Set up automated execution using Cron Expressions.
- Pipeline Management: Dashboard to monitor job status, execution history, and control (Start/Pause/Resume) ETL tasks.

## 🏗 Project Structure

<pre>
etl-pipeline-project/
├── backend/                             # Spring Boot Application (Java)
│   ├── src/main/java/com/quang/etl/
│   │   ├── config/                      # System Config (Quartz, CORS, DB)
│   │   ├── controller/                  # REST API Endpoints (Pipeline, Jobs)
│   │   ├── service/                     # Business Logic (ETL, Scheduler)
│   │   ├── job/                         # Quartz Job Execution (Worker logic)
│   │   ├── model/                       # Data Models (DTO, Entity)
│   │   ├── repository/                  # Spring Data JPA (MySQL)
│   │   └── util/                        # Helpers (SqlGenerator, TypeMapper)
│   ├── src/main/resources/
│   │   ├── schema-quartz.sql            # Quartz System Tables Script
│   │   └── application.yml              # System Configuration
│   └── pom.xml                          # Maven Dependencies
├── frontend/                            # React Application (Vite)
│   ├── src/
│   │   ├── api/                         # Axios Config & API Calls
│   │   ├── components/                  # Reusable UI Components
│   │   ├── features/                    # Modules: Connection, Mapping, Scheduler
│   │   ├── hooks/                       # Custom React Hooks
│   │   ├── pages/                       # Dashboard, Create Pipeline
│   │   ├── store/                       # State Management (Zustand/Redux)
│   │   ├── utils/                       # Helpers (Cron parser, Formatter)
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── index.html
│   ├── vite.config.js
│   └── package.json                     # NPM Dependencies
└── README.md                            # Project Documentation
</pre>

## 🛠 Tech Stack
- Backend: Java 17, Spring Boot 3, Spring Data JPA, Quartz Scheduler, Apache POI (Excel).
- Frontend: React (Vite), Axios, Tailwind CSS, Lucide Icons.
- Database: MySQL (Target & Quartz Store).

## 📝 Setup Instructions
1. Database Setup

Create a MySQL database and run the Quartz initialization scripts:
``` 
CREATE DATABASE etl_pipeline;
-- Execute the quartz.sql script found in the quartz-scheduler library.

```

2. Backend Configuration (application.properties)

Update your database credentials:

```
spring.datasource.url=jdbc:mysql://localhost:3306/etl_pipeline
spring.datasource.username=root
spring.datasource.password=your_password

# Quartz Properties
spring.quartz.job-store-type=jdbc
spring.quartz.jdbc.initialize-schema=always
```

3. Run the Project

- Backend: Run ./mvnw spring-boot:run
- Frontend: Run npm install then npm run dev
## 📋 API Overview

| Method | Endpoint                              | Description                          | Request Body / Params                     |
|--------|----------------------------------------|--------------------------------------|-------------------------------------------|
| GET    | /api/etl/sources/columns              | Get list of columns from a source    | type=POSTGRES&url=...                     |
| POST   | /api/etl/pipeline                     | Create table & Register Quartz Job   | PipelineDTO (JSON)                        |
| GET    | /api/etl/jobs                         | List all scheduled ETL jobs          | None                                      |
| PATCH  | /api/etl/jobs/{name}/pause            | Pause a specific ETL job             | jobName (Path Variable)                   |
| PATCH  | /api/etl/jobs/{name}/resume           | Resume a paused ETL job              | jobName (Path Variable)                   |
| DELETE | /api/etl/pipeline/{id}                | Delete pipeline & stop Schedule      | id (Path Variable)                        |
| GET    | /api/etl/history                      | Get execution logs of all jobs       | None                                      |
