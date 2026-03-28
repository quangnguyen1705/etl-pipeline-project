package com.fredericknguyen.etl.service;

import com.fredericknguyen.etl.model.dto.ColumnMappingDTO;
import com.fredericknguyen.etl.utility.SqlGenerator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class EtlService {

    private final JdbcTemplate mysqlJdbcTemplate;

    private final SchedulerService schedulerService;

    /**
     * Bước 1: Khởi tạo bảng đích và đăng ký Job
     */
    @Transactional
    @SuppressWarnings("unchecked")
    public void createPipeline(Map<String, Object> request) throws Exception {
        String targetTable = (String) request.get("targetTable");
        String sourceType = (String) request.get("sourceType");
        List<ColumnMappingDTO> mappings = (List<ColumnMappingDTO>) request.get("mappings");
        String cronExpression = (String) request.get("cron");

        // 1. Tạo câu lệnh SQL DDL và thực thi tạo bảng trong MySQL
        String createTableSql = SqlGenerator.generateCreateTableSql(targetTable, sourceType, mappings);
        if (createTableSql != null) {
            mysqlJdbcTemplate.execute(createTableSql);
            log.info("Created target table: {}", targetTable);
        } else {
            throw new IllegalArgumentException("Failed to generate CREATE TABLE SQL");
        }

        // 2. Lưu cấu hình và đăng ký lịch với Quartz
        schedulerService.scheduleETLJob(targetTable, cronExpression, request);
    }

    /**
     * Bước 2: Logic thực thi đẩy dữ liệu (Được gọi từ Quartz Job)
     */
    public void executeEtlProcess(String sourceUrl, String user, String pass, 
                                 String sourceTable, String targetTable, 
                                 List<ColumnMappingDTO> mappings) {
        
        // Tạo câu lệnh SELECT từ nguồn
        String selectSql = "SELECT " + 
            String.join(", ", mappings.stream().map(m -> m.getSourceColumnName()).toList()) +
            " FROM " + sourceTable;

        // Tạo câu lệnh INSERT vào MySQL
        List<String> targetCols = mappings.stream().map(m -> m.getTargetColumn()).toList();
        String insertSql = SqlGenerator.generateInsertSql(targetTable, targetCols);

        if (insertSql == null) {
            log.error("Failed to generate INSERT SQL for table {}", targetTable);
            return;
        }

        // Kết nối và chuyển dữ liệu
        try (Connection sourceConn = DriverManager.getConnection(sourceUrl, user, pass);
             Statement stmt = sourceConn.createStatement();
             ResultSet rs = stmt.executeQuery(selectSql)) {

            List<Object[]> batchArgs = new ArrayList<>();
            int batchSize = 1000;

            while (rs.next()) {
                Object[] row = new Object[targetCols.size()];
                for (int i = 0; i < targetCols.size(); i++) {
                    row[i] = rs.getObject(i + 1);
                }
                batchArgs.add(row);

                // Thực hiện Batch Insert để tối ưu hiệu năng
                if (batchArgs.size() >= batchSize) {
                    mysqlJdbcTemplate.batchUpdate(insertSql, batchArgs);
                    batchArgs.clear();
                }
            }
            
            // Insert nốt số bản ghi còn lại
            if (!batchArgs.isEmpty()) {
                mysqlJdbcTemplate.batchUpdate(insertSql, batchArgs);
            }

            log.info("ETL Success: Data migrated to {}", targetTable);

        } catch (SQLException e) {
            log.error("ETL Failed for table {}: {}", targetTable, e.getMessage());
        }
    }
}
