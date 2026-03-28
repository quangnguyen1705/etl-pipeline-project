package com.fredericknguyen.etl.model.dto;

public class ColumnMappingDTO {
    private String sourceColumnName;
    private String targetColumnName; // Người dùng có thể đổi tên cột
    private String sourceDataType;   // Ví dụ: "int4"
    // Getter & Setter...

    public String getSourceColumnName() {
        return sourceColumnName;
    }

    public void setSourceColumnName(String sourceType) {
        this.sourceColumnName = sourceType;
    }

    public String getTargetColumn() {
        return targetColumnName;
    }

    public void setTargetColumn(String targetColumn) {
        this.targetColumnName = targetColumn;
    }

     public String getSourceDataType() {
        return sourceDataType;
    }

    public void setSourceDataType(String sourceDataType) {
        this.sourceDataType = sourceDataType;
    }
}