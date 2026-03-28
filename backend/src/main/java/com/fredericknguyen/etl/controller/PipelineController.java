package com.fredericknguyen.etl.controller;

import com.fredericknguyen.etl.model.dto.ColumnMetadataDTO;
import com.fredericknguyen.etl.service.MetadataService;
import com.fredericknguyen.etl.service.EtlService;
import com.fredericknguyen.etl.service.SchedulerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/etl")
@CrossOrigin(origins = "*") // Cho phép React kết nối không bị chặn
public class PipelineController {

    @Autowired
    private MetadataService metadataService;

    @Autowired
    private EtlService etlService;

    @Autowired
    private SchedulerService schedulerService;

    /**
     * 1. Lấy danh sách cột từ DB nguồn để người dùng chọn trên UI
     */
    @PostMapping("/fetch-columns")
    public ResponseEntity<List<ColumnMetadataDTO>> fetchColumns(@RequestBody Map<String, String> config) {
        try {
            List<ColumnMetadataDTO> columns = metadataService.getSourceColumns(
                    config.get("driver"),
                    config.get("url"),
                    config.get("user"),
                    config.get("pass"),
                    config.get("tableName")
            );
            return ResponseEntity.ok(columns);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 2. Tạo Pipeline: Tạo bảng MySQL + Đặt lịch Quartz
     */
    @PostMapping("/create-pipeline")
    public ResponseEntity<String> createPipeline(@RequestBody Map<String, Object> pipelineRequest) {
        try {
            etlService.createPipeline(pipelineRequest);
            return ResponseEntity.ok("Pipeline created and scheduled successfully!");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    /**
     * 3. Các API điều khiển Job (Tạm dừng/Chạy lại/Xóa)
     */
    @PatchMapping("/jobs/{targetTable}/pause")
    public ResponseEntity<Void> pause(@PathVariable String targetTable) throws Exception {
        schedulerService.pauseJob(targetTable);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/jobs/{targetTable}/resume")
    public ResponseEntity<Void> resume(@PathVariable String targetTable) throws Exception {
        schedulerService.resumeJob(targetTable);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/jobs/{targetTable}")
    public ResponseEntity<Void> delete(@PathVariable String targetTable) throws Exception {
        schedulerService.deleteJob(targetTable);
        return ResponseEntity.ok().build();
    }
}