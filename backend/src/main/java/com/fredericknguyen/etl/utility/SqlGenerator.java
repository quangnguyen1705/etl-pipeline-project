package com.fredericknguyen.etl.utility;

import com.fredericknguyen.etl.model.dto.ColumnMappingDTO;
import java.util.List;
import java.util.stream.Collectors;

public class SqlGenerator {

    private SqlGenerator() {
        // Utility class, should not be instantiated
    }

    /**
     * Tạo câu lệnh DDL: CREATE TABLE ...
     * @param targetTableName Tên bảng đích trong MySQL
     * @param sourceType Loại DB nguồn (POSTGRESQL, SQLSERVER)
     * @param mappings Danh sách các cột người dùng đã chọn từ Frontend
     */
    public static String generateCreateTableSql(String targetTableName, String sourceType, List<ColumnMappingDTO> mappings) {
        
        StringBuilder sql = new StringBuilder();
        sql.append("CREATE TABLE IF NOT EXISTS `").append(targetTableName).append("` (\n");
        
        // Thêm cột ID tự tăng làm Primary Key (Tốt cho MySQL)
        sql.append("  `etl_id` INT AUTO_INCREMENT PRIMARY KEY,\n");

        // Map từng cột từ nguồn sang đích
        String columnsSql = mappings.stream()
            .map(col -> {
                String mysqlType = TypeMapper.toMysqlType(sourceType, col.getSourceColumnName());
                return "  `" + col.getTargetColumn() + "` " + mysqlType;
            })
            .collect(Collectors.joining(",\n"));

        sql.append(columnsSql);
        sql.append("\n) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;");

        return sql.toString();
    }

    /**
     * Tạo câu lệnh INSERT động để đổ dữ liệu
     */
    public static String generateInsertSql(String targetTableName, List<String> targetColumns) {
        String cols = targetColumns.stream().map(c -> "`" + c + "`").collect(Collectors.joining(", "));
        String placeholders = targetColumns.stream().map(c -> "?").collect(Collectors.joining(", "));
        
        return "INSERT INTO `" + targetTableName + "` (" + cols + ") VALUES (" + placeholders + ")";
    }
}