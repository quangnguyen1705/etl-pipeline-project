package com.fredericknguyen.etl.utility;

import java.util.HashMap;
import java.util.Map;

public class TypeMapper {

    private static final String DEFAULT_VARCHAR = "VARCHAR(255)";
    private static final Map<String, String> postgresToMysql = new HashMap<>();
    private static final Map<String, String> sqlServerToMysql = new HashMap<>();

    private TypeMapper() {
        // Hide implicit public constructor
    }

    static {
        // --- Mapping từ PostgreSQL sang MySQL ---
        postgresToMysql.put("int4", "INT");
        postgresToMysql.put("int8", "BIGINT");
        postgresToMysql.put("varchar", DEFAULT_VARCHAR);
        postgresToMysql.put("text", "TEXT");
        postgresToMysql.put("bool", "BOOLEAN");
        postgresToMysql.put("float8", "DOUBLE");
        postgresToMysql.put("timestamp", "DATETIME");
        postgresToMysql.put("date", "DATE");
        postgresToMysql.put("numeric", "DECIMAL(19,4)");

        // --- Mapping từ SQL Server sang MySQL ---
        sqlServerToMysql.put("int", "INT");
        sqlServerToMysql.put("bigint", "BIGINT");
        sqlServerToMysql.put("nvarchar", DEFAULT_VARCHAR);
        sqlServerToMysql.put("varchar", DEFAULT_VARCHAR);
        sqlServerToMysql.put("bit", "BOOLEAN");
        sqlServerToMysql.put("datetime", "DATETIME");
        sqlServerToMysql.put("decimal", "DECIMAL(19,4)");
    }

    /**
     * Chuyển đổi kiểu dữ liệu nguồn sang kiểu dữ liệu MySQL
     * @param sourceType Loại DB nguồn (POSTGRES, SQLSERVER, EXCEL)
     * @param sourceDataType Kiểu dữ liệu gốc từ Metadata
     * @return Kiểu dữ liệu tương ứng trong MySQL
     */
    public static String toMysqlType(String sourceType, String sourceDataType) {
        String type = sourceDataType.toLowerCase();
        
        if ("POSTGRESQL".equalsIgnoreCase(sourceType)) {
            return postgresToMysql.getOrDefault(type, DEFAULT_VARCHAR);
        } else if ("SQLSERVER".equalsIgnoreCase(sourceType)) {
            return sqlServerToMysql.getOrDefault(type, DEFAULT_VARCHAR);
        } else if ("EXCEL".equalsIgnoreCase(sourceType)) {
            // Excel thường trả về String hoặc Double
            return DEFAULT_VARCHAR; 
        }
        
        return DEFAULT_VARCHAR; // Mặc định nếu không khớp
    }
}
