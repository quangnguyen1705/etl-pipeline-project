package com.fredericknguyen.etl.service;

import com.fredericknguyen.etl.model.dto.ColumnMetadataDTO;
import org.springframework.stereotype.Service;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class MetadataService {

    /**
     * Lấy danh sách cột từ bảng nguồn
     */
    public List<ColumnMetadataDTO> getSourceColumns(String driverClassName, String url, String user, String pass, String tableName) throws SQLException {
        List<ColumnMetadataDTO> columns = new ArrayList<>();
        
        // Kết nối tạm thời tới DB nguồn
        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            // Lấy danh sách columns của table
            try (ResultSet rs = metaData.getColumns(null, null, tableName, null)) {
                while (rs.next()) {
                    String columnName = rs.getString("COLUMN_NAME");
                    String typeName = rs.getString("TYPE_NAME"); // Ví dụ: int4, varchar, text
                    int columnSize = rs.getInt("COLUMN_SIZE");
                    
                    columns.add(new ColumnMetadataDTO(columnName, typeName, columnSize));
                }
            }
        }
        return columns;
    }
}